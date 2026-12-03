# Mini Exchange
 
A small stock exchange built in Kotlin: simulated traders send orders, a matching engine turns them into trades, and the trades are stored, served and watched by an AI surveillance agent. Everything runs locally on Kafka and Kubernetes.
 
This is a learning project for Kotlin, Kafka, Kubernetes and building AI into backend systems. All application code is written by hand; AI is used for research, explanations and code review.
 
## Architecture
 
```mermaid
flowchart LR
    SIM[Trader simulator] -->|orders.submitted| RISK[Risk service]
    RISK -->|orders.accepted| ME[Matching engine]
    ME -->|trades| ING[Ingestion]
    ME -->|trades| MD[Market data API]
    ME -->|trades| SURV[Surveillance agent]
    ME -->|trades| RISK
    ING --> PG[(Postgres)]
    ING --> MINIO[(MinIO / Parquet)]
    MD --> REDIS[(Redis)]
    SURV --> LLM[LLM]
```
 
All apps communicate only through Kafka. Every topic is keyed by ticker, so all events for one stock stay in order.
 
**Current state (phase 1):** the simulator produces trades directly to the `trades` topic and ingestion stores them in Postgres. The matching engine and risk service come in later phases.
 
## Modules
 
| Module | Type | Purpose |
| --- | --- | --- |
| `libs/domain` | Kotlin library | Shared types: `Ticker`, `Price`, `Quantity`, `Side`, `Order`, `Trade` |
| `libs/schemas` | Kotlin library | Avro/Protobuf message schemas *(planned)* |
| `libs/matching-core` | Kotlin library | Order book and matching logic, pure and deterministic *(planned)* |
| `libs/surveillance-rules` | Kotlin library | Rule-based detection of suspicious trading *(planned)* |
| `apps/simulator` | Spring Boot app | Simulated traders: market makers, noise and momentum traders, planted bad actors |
| `apps/ingestion` | Spring Boot app | Consumes trades and stores them idempotently in Postgres |
| `apps/risk-service` | Spring Boot app | Pre-trade checks (cash, shares, limits) and balance updates *(planned)* |
| `apps/matching-engine` | Spring Boot app | Kafka wrapper around `matching-core` *(planned)* |
| `apps/market-data-api` | Spring Boot app | Latest prices and candles, cached in Redis *(planned)* |
| `apps/surveillance-agent` | Spring Boot app | AI agent that investigates flagged activity and writes case reports *(planned)* |
 
Libraries never depend on apps, and apps never depend on each other.
 
## Tech stack
 
- **Language:** Kotlin on JDK 21
- **Framework:** Spring Boot
- **Build:** Gradle (Kotlin DSL), version catalog, convention plugins in `build-logic/`
- **Messaging:** Apache Kafka (KRaft mode)
- **Storage:** PostgreSQL, Redis, MinIO
- **Testing:** Kotest, Testcontainers, k6 for load tests
- **Runtime:** Docker Compose (phase 1), then k3d/k3s with Helm, Strimzi and CloudNativePG
- **Observability:** Prometheus, Grafana, OpenTelemetry
- **AI:** Koog (JetBrains) with Claude or a local model via Ollama
 
## Getting started
 
### Prerequisites
 
- JDK 21
- Docker with Docker Compose
 
### Run locally
 
Start Kafka and Postgres:
 
```bash
docker compose -f deploy/docker-compose.yml up -d
```
 
Build and test everything:
 
```bash
./gradlew build
```
 
Run the apps (each in its own terminal):
 
```bash
./gradlew :apps:ingestion:bootRun
./gradlew :apps:simulator:bootRun
```
 
Watch trades arrive on the topic:
 
```bash
docker compose -f deploy/docker-compose.yml exec kafka \
  /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 --topic trades --property print.key=true
```
 
The exact path to the Kafka scripts depends on the Kafka image used in `docker-compose.yml`.
 
## Key design decisions
 
Recorded as ADRs in [`docs/adr/`](docs/adr/).
 
- **Prices are `Long` ticks** (1 tick = 0.01 NOK) in a Kotlin value class, never floating point
- **Ticker is the Kafka partition key**, so ordering is per stock and the engine scales by partition
- **The matching engine is event sourced** from the orders topic, with periodic snapshots
- **Consumers are idempotent**: every order and trade has a unique ID, and writes are upserts
- **Matching uses price-time priority**, and trades execute at the resting order's price
 
## Roadmap
 
- [ ] **Phase 1: Kotlin and first pipeline.** Simulator → Kafka → ingestion → Postgres in Docker Compose
- [ ] **Phase 2: Matching engine.** Order books, trader types, event sourcing, property-based tests
- [ ] **Phase 3: Kubernetes.** Helm charts, Strimzi, CloudNativePG, Prometheus and Grafana, CI
- [ ] **Phase 4: Risk and hardening.** Risk service, idempotency, load tests
- [ ] **Phase 5: Surveillance agent.** Detection rules, AI investigation, evals against planted bad actors
 
**Not in scope:** real money, real market data, cloud deployment, user accounts.
 

