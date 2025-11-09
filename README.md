# ☀️ Weather SDK Project (Java 21, Gradle, Spring Boot)

## Structure
```
weather-sdk/
├── sdk/       → standalone SDK library (no Spring deps)
└── client/    → Spring Boot demo using the SDK
```

## Features
- Java 21, Gradle multi-module
- SDK: caching (10 min TTL, 10 cities max), polling (default 5 min)
- HTTP via `java.net.http`
- JSON via Jackson `ObjectMapper`
- Retry in client (`spring-retry`)
- Swagger UI (`springdoc-openapi`)
- MapStruct + Lombok
- Global error handling
- Logging with SLF4J
- Javadoc for SDK public API

## Run
```bash
./gradlew bootRun
```
Swagger UI: http://localhost:8080/swagger-ui.html

Example:
```
GET http://localhost:8080/api/weather?city=London
```

## Config
`client/src/main/resources/application.yml`:
```yaml
weather:
  api:
    key: YOUR_API_KEY_HERE
    mode: ON_DEMAND
```

## Future Enhancements
- Resilience4j Circuit Breaker for SDK calls
- Bucket4j-based Rate Limiting per API key
- Redis distributed cache
