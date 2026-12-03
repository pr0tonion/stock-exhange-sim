# Mini Exchange

Learning project: a mini stock exchange in Kotlin on local Kubernetes.
The owner is learning Kotlin and writes ALL application code by hand.

## Rules for AI assistants
- Do NOT write application or business logic (domain types, matching,
  Kafka consumers/producers, services, tests). Explain, review and suggest instead.
- Allowed with asking: Gradle build files, build-logic convention plugins,
  version catalog, Docker Compose, CI workflows, empty module skeletons.
- When reviewing code, point out problems and explain why, but let the owner fix them.
- Prefer idiomatic Kotlin and explain idioms when suggesting them.

## Structure
- libs/   pure Kotlin libraries, no Spring (domain, schemas, matching-core, surveillance-rules)
- apps/   Spring Boot apps, deployable; they talk only via Kafka
- deploy/ docker-compose, k3d config, Helm charts
- docs/adr/ architecture decision records

## Conventions
- Gradle Kotlin DSL, version catalog in gradle/libs.versions.toml,
  shared config in build-logic/ (included build, not buildSrc)
- Base package: com.<yourname>.exchange
- Prices are Long ticks (1 tick = 0.01 NOK) in a value class, never Double
- Libraries never depend on apps; apps never depend on each other
