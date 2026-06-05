# Payment Platform — Microservices Demo

A production-style microservices demo built with **Java 21**, **Spring Boot 3.x**, **Spring Cloud Gateway**, and **Netflix Eureka**.  
Demonstrates **service discovery** and **client-side load balancing** without any added complexity.

---

## Architecture

```
Client (curl / browser)
        │
        ▼
┌──────────────────┐
│   API Gateway    │  :8080  — single entry point, routes via lb://
│  (Spring Cloud   │
│    Gateway)      │
└────────┬─────────┘
         │  registers & discovers via
         ▼
┌──────────────────┐
│  Eureka Server   │  :8761  — service registry & health dashboard
└──────┬───────────┘
       │ registered services
  ┌────┴─────────────────────┐
  │            │             │
  ▼            ▼             ▼
user-service  order-service  payment-service
  :8081         :8082          :8083
```

### How requests flow

1. Client calls `GET http://localhost:8080/users`
2. Gateway matches the `/users/**` predicate → resolves `lb://user-service`
3. **Spring Cloud LoadBalancer** asks Eureka for all healthy `user-service` instances
4. A live instance is chosen (round-robin by default) and the request is forwarded
5. The response includes a `"served-by"` field showing exactly which instance handled it

---

## Project Structure

```
payment-platform/
├── pom.xml                          ← parent POM (dependency management)
│
├── eureka-server/                   ← Service Registry
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../EurekaServerApplication.java
│       └── resources/application.yml
│
├── api-gateway/                     ← Single entry point, lb:// routing
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../ApiGatewayApplication.java
│       └── resources/application.yml
│
├── user-service/                    ← GET /users, /users/{id}
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── UserServiceApplication.java
│       └── controller/
│           ├── User.java            ← Java 21 record
│           └── UserController.java
│
├── order-service/                   ← GET /orders, /orders/{id}, /orders/user/{userId}
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── OrderServiceApplication.java
│       └── controller/
│           ├── Order.java
│           └── OrderController.java
│
└── payment-service/                 ← GET /payments, /payments/{id}, /payments/order/{orderId}
    ├── pom.xml
    └── src/main/java/.../
        ├── PaymentServiceApplication.java
        └── controller/
            ├── Payment.java
            └── PaymentController.java
```

---

## Prerequisites

| Tool      | Version  |
|-----------|----------|
| Java      | 21+      |
| Maven     | 3.9+     |

---

## Running the Platform

### Step 1 — Build all modules

```bash
cd payment-platform
mvn clean package -DskipTests
```

### Step 2 — Start Eureka Server first

```bash
cd eureka-server
mvn spring-boot:run
```

Open the Eureka dashboard: **http://localhost:8761**  
You should see an empty registry — no services yet.

### Step 3 — Start the three microservices

Open three separate terminals:

```bash
# Terminal 1
cd user-service && mvn spring-boot:run

# Terminal 2
cd order-service && mvn spring-boot:run

# Terminal 3
cd payment-service && mvn spring-boot:run
```

Refresh the Eureka dashboard — all three services should now appear as **UP**.

### Step 4 — Start the API Gateway

```bash
cd api-gateway && mvn spring-boot:run
```

---

## Testing the Endpoints

All requests go through the Gateway on port **8080**.

```bash
# List all users
curl http://localhost:8080/users

# Get a single user
curl http://localhost:8080/users/1

# List all orders
curl http://localhost:8080/orders

# Get orders for a specific user
curl http://localhost:8080/orders/user/1

# List all payments
curl http://localhost:8080/payments

# Get payment for a specific order
curl http://localhost:8080/payments/order/101
```

Every response includes a `"served-by"` field, e.g.:
```json
{
  "service":   "user-service",
  "served-by": "localhost:8081",
  "users": [...]
}
```

---

## Demonstrating Load Balancing

Start a **second instance** of any service on a different port:

```bash
# Second instance of user-service on port 8084
cd user-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8084"
```

Eureka now shows **two instances** of `user-service`.  
Send several requests and watch the `"served-by"` field alternate between ports:

```bash
for i in {1..6}; do
  curl -s http://localhost:8080/users | grep served-by
done
```

Expected output (round-robin):
```
"served-by": "localhost:8081"
"served-by": "localhost:8084"
"served-by": "localhost:8081"
"served-by": "localhost:8084"
...
```

This is **client-side load balancing** — the Gateway itself picks the instance using Spring Cloud LoadBalancer, with no external load balancer required.

---

## Key Configuration Explained

### Why `lb://` in the Gateway?

```yaml
# api-gateway/src/main/resources/application.yml
routes:
  - id: user-service-route
    uri: lb://user-service      # ← "lb" = load-balanced, not a hostname
    predicates:
      - Path=/users/**
```

The `lb://` scheme tells Spring Cloud Gateway to resolve the service name  
through **Eureka** and apply **Spring Cloud LoadBalancer** (round-robin by default).  
Without `lb://`, you would need to hard-code `http://localhost:8081`.

### Why `spring.application.name` matters

Each service declares its name in `application.yml`:

```yaml
spring:
  application:
    name: user-service   # ← registered in Eureka under this exact name
```

The gateway's `lb://user-service` **must match** this name exactly (case-insensitive).

### Why Eureka Server has `register-with-eureka: false`

```yaml
# eureka-server/application.yml
eureka:
  client:
    register-with-eureka: false   # ← the server doesn't register itself
    fetch-registry: false
```

The Eureka Server is the registry. It has no reason to register with itself.

---

## Port Reference

| Service          | Port |
|------------------|------|
| Eureka Server    | 8761 |
| API Gateway      | 8080 |
| user-service     | 8081 |
| order-service    | 8082 |
| payment-service  | 8083 |

Second instances (for load balancing demo):

| Service               | Port |
|-----------------------|------|
| user-service (2nd)    | 8084 |
| order-service (2nd)   | 8085 |
| payment-service (2nd) | 8086 |

---

## Technology Summary

| Component                        | Role                                                       |
|----------------------------------|------------------------------------------------------------|
| **Netflix Eureka Server**        | Service registry — stores where each service is running    |
| **Eureka Client** (each service) | Registers itself and sends heartbeats to the server        |
| **Spring Cloud Gateway**         | Routes incoming HTTP requests to the correct service       |
| **Spring Cloud LoadBalancer**    | Picks a healthy instance from Eureka (replaces Ribbon)     |
| **`lb://` URI scheme**           | Signals the gateway to use load-balanced discovery routing |
| **Java 21 records**              | Concise, immutable model classes                           |

---

## What this demo does NOT include (intentionally)

- Security / authentication (Spring Security, OAuth2)
- Distributed tracing (Zipkin, Micrometer)
- Rate limiting or circuit breakers (Resilience4j)
- Config Server (Spring Cloud Config)
- Persistent storage (JPA / databases)
- Docker / Kubernetes

These are standard production additions, kept out to focus solely on  
**service discovery** and **load balancing** concepts.
