# Reactive Payment Microservice (Spring WebFlux + Kafka + MongoDB)

Microservicio reactivo y no bloqueante para el procesamiento de transacciones financieras, desarrollado con **Java 17** y **Spring Boot 3.4 (WebFlux)**.

## Arquitectura y Flujo Reactivo
1. **Recepción Asíncrona:** Expone endpoints reactivos (`Mono` / `Flux`) sobre Netty (`/api/pagos`).
2. **Integración Externa No Bloqueante:** Consulta tasas de cambio en tiempo real mediante `WebClient` con manejo de resiliencia (`onErrorReturn`).
3. **Persistencia Reactiva:** Almacena las transacciones en **MongoDB** usando `ReactiveMongoRepository`.
4. **Arquitectura Orientada a Eventos:** Publica eventos de confirmación en **Apache Kafka** (`pagos-procesados`) de forma asíncrona.

## Stack Tecnológico
* **Lenguaje & Framework:** Java 17, Spring Boot 3.4, Spring WebFlux (Project Reactor)
* **Base de Datos:** MongoDB (Reactive Streams)
* **Mensajería:** Apache Kafka (KRaft mode) + Kafka UI
* **Contenedores:** Docker & Docker Compose
* **Testing:** JUnit 5, Mockito, Reactor `StepVerifier`

## Cómo ejecutarlo localmente

### 1. Levantar infraestructura con Docker
```bash
docker compose up -d
```
* **Kafka UI:** `http://localhost:8085`
* **MongoDB:** `localhost:27017`

### 2. Ejecutar el microservicio
```bash
./mvnw spring-boot:run
```

### 3. Probar el endpoint
```bash
curl -X POST http://localhost:8080/api/pagos \
  -H "Content-Type: application/json" \
  -d '{"clienteId": "CLI-90812", "monto": 100.0, "moneda": "USD"}'
```
