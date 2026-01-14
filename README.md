# Configuration Management Service

A microservice for managing application configurations with support for database persistence, caching, and real-time updates via Kafka.

## Tech Stack
* **Java 21**
* **Spring Boot 3.4.1**
* **PostgreSQL 15** 
* **Redis 7** 
* **Kafka 7.5** 
* **Docker Compose** 

## 🛠 How to Run

1.  **Start Infrastructure:**
    ```bash
    docker compose up -d
    ```
    *Wait for all 4 containers (Postgres, Redis, Zookeeper, Kafka) to be healthy.*

2.  **Run Application:**
    Run the `ConfigServiceApplication` main class in your IDE or use Gradle:
    ```bash
    ./gradlew bootRun
    ```

3.  **Access Swagger UI:**
    Open [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) to test the API.

## ⚡ Features Implemented

### 1. Persistence (PostgreSQL)
* Configurations are stored permanently in the database.
* Uses Spring Data JPA for data access.

### 2. Performance (Redis Caching)
* **Read-Through Caching:** `GET` requests check Redis first.
* **Cache Eviction:** Updates/Deletes automatically clear the cache to prevent stale data.

### 3. Event Broadcasting (Kafka)
* Every time a configuration is created or updated, an event is published to the `config-updates` topic.
* This allows other microservices to react to changes in real-time.

## 🧪 Testing
**Automated Tests (JUnit)**
Run the automated integration suite to verify business logic and validation rules:
```bash
./gradlew test
```
* **API Testing:** Use the Swagger UI to Create/Read configs.
* **Cache Verification:** Observe console logs. First request logs "Fetching from DB", subsequent requests are silent (Cache Hit).
* **Kafka Verification:** Update a config and observe the `Kafka message` log entry.