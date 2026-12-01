# Bet Settlement Service

A Spring Boot service that simulates sports-betting event outcome handling and bet settlement:

```
POST /api/v1/event-outcomes
        │
        ▼
  Kafka topic: event-outcomes ──► EventOutcomeKafkaListener
                                          │
                                          ▼
                                  BetMatchingService ── finds PENDING bets for the event (H2 in-memory DB)
                                          │                and decides WON / LOST per bet
                                          ▼
                          RocketMQ topic: bet-settlements ──► BetSettlementRocketMqListener
                                                                       │
                                                                       ▼
                                                              BetSettlementService ── marks the bet WON/LOST
```

**Stack:** Java 21, Spring Boot 3.5, Spring Kafka, RocketMQ Spring 2.3, Spring Data JPA + H2 (in-memory), springdoc (Swagger UI).

---

## Running it

You need **Docker** (with Docker Compose). Option B also needs **Java 21**; the Maven wrapper is included, so Maven is not.

### Option A: everything in Docker (one command)

```bash
docker compose --profile app up --build
```

This starts Kafka, a RocketMQ name server and broker, creates the `bet-settlements` topic, then builds and starts the app on <http://localhost:8080>. The first build takes a few minutes while dependencies download.

### Option B: app on your machine, brokers in Docker

```bash
BROKER_IP=127.0.0.1 docker compose up -d
./mvnw spring-boot:run
```

`BROKER_IP=127.0.0.1` makes the RocketMQ broker advertise an address your host can reach. Leave it out for Option A.

### Option C: without RocketMQ (mock producer)

The assignment allows mocking RocketMQ. With the `mock-rocketmq` profile, the producer **logs the payload** and hands it straight to the settlement service, so bets still get settled:

```bash
docker compose up -d kafka
SPRING_PROFILES_ACTIVE=mock-rocketmq ./mvnw spring-boot:run
```

### Stopping

```bash
docker compose --profile app down
```

---

## Using it

On startup the app seeds 5 sample bets:

| betId | userId | eventId | marketId | bet on (winnerId) | amount |
|------:|-------:|--------:|---------:|------------------:|-------:|
| 1 | 1 | 1001 | 1 | 1 | 10.00 |
| 2 | 2 | 1001 | 1 | 2 | 25.50 |
| 3 | 3 | 1001 | 1 | 1 | 5.00 |
| 4 | 1 | 1002 | 2 | 7 | 100.00 |
| 5 | 4 | 1002 | 2 | 8 | 40.00 |

**1. Publish an event outcome (participant 1 wins event 1001):**

```bash
curl -i -X POST localhost:8080/api/v1/event-outcomes \
  -H 'Content-Type: application/json' \
  -d '{"eventId": 1001, "eventName": "Team A vs Team B", "eventWinnerId": 1}'
```

The response is `202 Accepted`: the outcome is in Kafka, and settlement happens asynchronously.

**2. Check the bets a moment later.** Bets 1 and 3 are `WON`, bet 2 is `LOST`, and event 1002 is untouched:

```bash
curl -s 'localhost:8080/api/v1/bets?eventId=1001'
```

The application log shows each hop:

```
KafkaEventOutcomePublisher     : Published outcome for event 1001 to event-outcomes-0@0
EventOutcomeKafkaListener      : Received event outcome EventOutcome[eventId=1001, ...]
BetMatchingService             : Event outcome for event 1001 ('Team A vs Team B'), winner 1: 3 pending bet(s) to settle
RocketMqBetSettlementPublisher : Sent settlement for bet 1 (WON) to RocketMQ, msgId ...
BetSettlementRocketMqListener  : Received settlement from RocketMQ BetSettlement[betId=1, ...]
BetSettlementService           : Settled bet 1 for user 1 as WON (amount 10.00)
```

### Endpoints

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/v1/event-outcomes` | Publish an event outcome to Kafka (`eventId`, `eventName`, `eventWinnerId`) |
| `POST` | `/api/v1/bets` | Place a bet (`userId`, `eventId`, `eventMarketId`, `eventWinnerId`, `amount`) |
| `GET`  | `/api/v1/bets?eventId=&status=` | List bets, optionally filtered by event and/or status (`PENDING`, `WON`, `LOST`) |
| `GET`  | `/api/v1/bets/{betId}` | Get one bet |

- **Swagger UI:** <http://localhost:8080/swagger-ui.html>
- **H2 console:** <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:bets`, user `sa`, no password)
- **Health:** <http://localhost:8080/actuator/health>

Errors are returned as RFC 9457 problem details: `400` for invalid input, `404` for an unknown bet, and `503` if Kafka is unreachable.

---

## Tests

```bash
./mvnw test
```

- `BetTest`: domain rules (win/lose decision, a bet can only be settled once).
- `BetMatchingServiceTest`, `BetSettlementServiceTest`: unit tests for the two use-case services, including duplicate-message handling.
- `SettlementFlowIntegrationTest`: the full flow from the HTTP API through an **embedded Kafka** broker to settled bets in the database, with RocketMQ mocked.

The tests need no Docker.

---

## Design notes

**Structure.** The code is organised by responsibility:

```
api/          REST controllers, request/response DTOs, error mapping
domain/       Bet (entity), BetStatus, EventOutcome (Kafka payload), BetSettlement (RocketMQ payload)
service/      use cases: BetMatchingService, BetSettlementService, BetService
              + ports: EventOutcomePublisher, BetSettlementPublisher
messaging/    adapters: kafka/ and rocketmq/ (publishers, listeners, mock publisher)
repository/   Spring Data JPA repository
config/       Kafka topic + error handler, clock, sample data
```

Services depend on the publisher **interfaces**, not on Kafka or RocketMQ classes. That is why RocketMQ can be swapped for the mock with a profile switch, without touching business code.

**Rich domain model.** `Bet` owns its rules. `resultFor(winnerId)` decides WON/LOST, `settle(...)` refuses to settle a bet twice or to "settle" it as PENDING, and the constructor rejects a non-positive amount. `BetSettlement.of(bet, outcome)` refuses to pair a bet with another event's outcome.

**Where the result is decided.** The matcher computes WON/LOST and puts it in the RocketMQ message, so the message is a self-contained instruction that can be audited. The consumer only applies it.

**Reliability choices:**
- **Idempotent settlement.** Kafka and RocketMQ deliver at-least-once, so the same outcome or settlement can arrive twice. `BetSettlementService` skips bets that are already settled instead of throwing, which would otherwise cause endless redelivery. `Bet` also has a `@Version` column for optimistic locking against concurrent consumers.
- **Kafka record key = event ID.** All outcomes for one event go to the same partition, which keeps them in order.
- **Synchronous Kafka send in the API.** The API returns `202` only after Kafka has acknowledged the record (`acks=all`, idempotent producer), and returns `503` otherwise.
- **Bad Kafka records don't block the consumer.** `ErrorHandlingDeserializer` plus a `DefaultErrorHandler` retries a failing record 3 times, then logs and skips it.
- **No DB transaction is held open while publishing** to RocketMQ in the matcher.

**Assumptions:**
- The event outcome has no market ID, so an outcome settles **all** pending bets on that event, across markets.
- No odds are given, so settlement only sets the status. No payout is calculated.
- IDs are numeric (`Long`).

### What I would add for production

- **Transactional outbox** (or Kafka transactions) between "read bets" and "send to RocketMQ". Right now a crash mid-batch relies on Kafka redelivery plus idempotent settlement to recover.
- A **dead-letter topic** instead of log-and-skip, and RocketMQ DLQ monitoring.
- Payout calculation from odds, and a wallet/ledger call on settlement.
- A real database with Flyway migrations, Testcontainers tests against real Kafka and RocketMQ, metrics and tracing.
