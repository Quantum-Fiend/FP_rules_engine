# PureFP Rules Engine

![PureFP Hero](assets/hero.png)

[![Scala](https://img.shields.io/badge/scala-3.3.1-blue.svg)](https://www.scala-lang.org)
[![Cats Effect](https://img.shields.io/badge/cats--effect-3.5.2-orange.svg)](https://typelevel.org/cats-effect/)
[![Status](https://img.shields.io/badge/status-production--ready-green.svg)]()
[![License](https://img.shields.io/badge/license-MIT-lightgrey.svg)]()

> A purely functional, type-safe, and extensible business rules engine built with **Scala 3**, **Cats Effect**, and **Tagless Final**.

## 🚀 Overview

**PureFP Rules Engine** is an industrial-grade system designed to execute complex business logic where **correctness**, **auditability**, and **composability** are paramount. Unlike traditional rule engines that rely on runtime reflection or mutable state, PureFP treats **Rules as Data** (ASTs), ensuring total isolation of logic from side effects.

### Key Capabilities
- **🛡️ 100% Type-Safe Domain**: Rules are immutable Algebraic Data Types (ADTs).
- **🔌 Tagless Final Architecture**: Logic is abstract over the effect type `F[_]`, allowing pluggable interpreters (IO, Id, Task).
- **🌍 Multi-Language Support**: One rule execution logic, multiple human-readable outputs (English, Spanish).
- **⚡ High Performance**: Non-blocking IO with Cats Effect and Doobie for persistence.
- **🐳 Docker Ready**: Full containerization for immediate deployment.

---

## 🏗️ Architecture

The system follows a strict **Functional Core / Imperative Shell** architecture, ensuring the business logic remains pure and testable.

### Layer Dependency Graph

```mermaid
graph TD
    subgraph "Imperative Shell"
        App[App Module] --> Infra[Infrastructure Module]
    end
    
    subgraph "Functional Core"
        Infra --> Core[Core Module]
        Core --> Domain[Domain Module]
    end

    style App fill:#f9f,stroke:#333,stroke-width:2px
    style Domain fill:#bbf,stroke:#333,stroke-width:2px
```

### Execution Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant API as RuleRoutes (Http4s)
    participant E as RuleEngine
    participant R as RuleRepository
    
    C->>API: POST /evaluate { facts }
    API->>E: run(facts)
    E->>R: loadRules()
    R-->>E: List[Rule]
    loop For Each Rule
        E->>E: evaluate(Condition, Facts)
    end
    E-->>API: List[EvaluationResult]
    API-->>C: 200 OK JSON
```

---

## 💻 Tech Stack

| Component | Technology | Description |
|-----------|------------|-------------|
| **Language** | Scala 3 | Advanced type features, Enums, Opaque types |
| **Effect System** | Cats Effect 3 | High-performance, concurrent, non-blocking IO |
| **Persistence** | Doobie | Pure functional JDBC layer for Postgres |
| **HTTP API** | Http4s | Type-safe, streaming HTTP server |
| **JSON** | Circe | Compile-time derived JSON codecs |
| **Testing** | Munit | Unit testing and property checking |

---

## 📸 Functionality and Demos

### 1. The Rule DSL
We define rules using a custom, type-safe DSL that reads like natural language but compiles to immutable data.

```scala
val highValueConfig = rule("high-value-transaction") {
  when("amount" > 10000 && "currency" === "USD")
  thenDo allow("Flagged for priority processing")
}
```

### 2. Multi-Language Output
The same logic is rendered into different human languages via interpreters.

**Console Output:**
```text
[INFO] --- Rules in English ---
[INFO] Rule 'adult-check': IF age is greater than 18 AND country is equal to US THEN ALLOW because Legal adult in US

[INFO] --- Reglas en Español ---
[INFO] Regla 'adult-check': SI age es mayor que 18 Y country es igual a US ENTONCES PERMITIR porque Legal adult in US
```

### 3. API Response
Evaluating facts against the engine returns a detailed, structured JSON response.

```bash
curl -X POST http://localhost:8080/evaluate \
  -d '{ "age": 25, "country": "US" }'
```

**Response:**
```json
[
  {
    "status": "allowed",
    "ruleId": "550e8400-e29b-41d4-a716-446655440000",
    "reason": "Legal adult in US"
  },
  {
    "status": "skipped",
    "ruleId": "771f9511-x88c-42e5-b827-559922331122"
  }
]
```

---

## 🚀 Getting Started

### Option A: Docker (Recommended)
You can run the entire stack (App + Postgres) with a single command.

```bash
docker-compose up --build
```

### Option B: Local SBT
If you have Scala installed:

```bash
sbt compile
sbt "project app" run
```

---

## 📂 Project Structure

```
purefp-rules-engine/
├── modules/
│   ├── domain/          # Zero dependencies. Pure data & Algebras.
│   ├── core/            # Business logic, DSL, Rule Engine.
│   ├── infrastructure/  # DB, HTTP, External Integrations.
│   └── app/             # Main entry point & Dependency Injection.
├── Dockerfile           # Production container definition.
└── docker-compose.yml   # Local environment orchestration.
```

---

*Built with ❤️ using Functional Programming Principles.*
