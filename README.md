# Journey Orchestration Platform

Enterprise-grade platform for orchestrating business journeys across multiple domains.

## 🚀 Features

- **Journey Orchestration**: Coordinate complex multi-step workflows
- **iPaaS Integration**: Connect to multiple systems (REST, Kafka, SOAP, etc.)
- **Event-Driven**: Kafka-based event backbone
- **Saga Pattern**: Distributed transaction management with compensations
- **Observability**: OpenTelemetry, Prometheus, distributed tracing
- **Reactive**: Built on Spring WebFlux for high performance
- **Resilient**: Circuit breaker, retry, timeout patterns

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    BFF / API Gateway                     │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│          Journey Orchestration Platform (JOP)           │
│                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │   Journey    │  │  Workflow    │  │   Saga       │  │
│  │ Orchestrator │──│   Engine     │──│   Pattern    │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  Connector   │  │    Event     │  │    Rules     │  │
│  │   Layer      │  │  Publisher   │  │    Engine    │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────┬──────────┬──────────┬────────────┘
                      │          │          │
         ┌────────────┘          │          └────────────┐
         │                       │                       │
┌────────▼────────┐    ┌────────▼────────┐    ┌────────▼────────┐
│   Domain        │    │     Kafka       │    │   External      │
│   Services      │    │   Event Bus     │    │   Partners      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 📦 Tech Stack

- **Backend**: Java 21, Spring Boot 3.2, Spring WebFlux
- **Workflow**: Temporal / Camunda 8
- **Database**: PostgreSQL
- **Cache**: Redis
- **Messaging**: Apache Kafka
- **Observability**: OpenTelemetry, Prometheus, Grafana
- **Resilience**: Resilience4j

## 🚦 Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+
- Docker & Docker Compose
- PostgreSQL 15+
- Apache Kafka 3.x
- Redis 7+

### Running with Docker Compose

```bash
# Start infrastructure
docker-compose up -d

# Run application
./mvnw spring-boot:run
```

### Building

```bash
mvn clean package
```

### Running Tests

```bash
mvn test
```

## 📚 API Documentation

Once running, access:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api-docs
- **Actuator**: http://localhost:8080/actuator

## 🎯 Example Usage

### 1. Start a Journey

```bash
curl -X POST http://localhost:8080/api/v1/journeys/start \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d '{
    "journeyCode": "onboarding",
    "businessId": "CPF123456789",
    "input": {
      "name": "João Silva",
      "email": "joao@example.com",
      "cpf": "12345678901"
    }
  }'
```

### 2. Check Journey Status

```bash
curl http://localhost:8080/api/v1/journeys/{instanceId}
```

### 3. Query by Correlation ID

```bash
curl http://localhost:8080/api/v1/journeys/correlation/{correlationId}
```

## 🔧 Configuration

Key configuration in `application.yml`:

```yaml
jop:
  orchestration:
    async-enabled: true
    default-timeout-seconds: 300
  connector:
    http:
      connect-timeout: 5000
      read-timeout: 30000
```

## 📊 Monitoring

- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000
- **Kafka UI**: http://localhost:8081

## 🏛️ Domain Model

### Core Entities

- **Journey**: Template/definition of a business journey
- **JourneyInstance**: Execution of a journey
- **Step**: Unit of work within a journey
- **StepExecution**: Execution of a step
- **Connector**: Integration connector (REST, Kafka, etc.)
- **Rule**: Business rule for decisions
- **DomainEvent**: Event sourcing for auditability

## 📖 Additional Documentation

- [Architecture Decision Records](docs/adr/)
- [Journey Modeling Guide](docs/journey-modeling.md)
- [Connector Development](docs/connector-development.md)
- [Deployment Guide](docs/deployment.md)

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create PR

## 📄 License

Apache License 2.0
