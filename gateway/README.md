# 🚪 API Gateway with JWT Authentication, Rate Limiting & Circuit Breaker

A **Spring Boot–based API Gateway** that sits in front of backend microservices and provides **JWT authentication**, **rate limiting**, **request routing**, and **fault tolerance using a circuit breaker**.  
This project demonstrates core **microservices architecture concepts** and production-grade gateway responsibilities.

---

## 📌 Features

- 🔐 **JWT Authentication**
    - Stateless authentication using JSON Web Tokens
    - All `/api/**` routes are protected
- 🚦 **Rate Limiting**
    - Limits requests per client (10 requests per minute)
    - Returns `429 Too Many Requests` when limit is exceeded
- 🔁 **Dynamic Request Routing**
    - Gateway forwards requests to backend services
    - Preserves headers, HTTP method, and request body
- 🧯 **Circuit Breaker (Resilience4j)**
    - Prevents cascading failures when backend is down
    - Returns `503 Service Unavailable` when circuit is open
- 🧪 **Easy Testing**
    - Fully testable via Postman or curl
- ⚙️ **Spring Boot 3 + Java 17**

---

## 🏗 Architecture Overview

Client
|
| (JWT Token)
v
API Gateway (Port 8080)
├── JWT Filter
├── Rate Limiter
├── Routing Service
└── Circuit Breaker
|
v
Backend Service (Port 8081)



---

## 🧰 Tech Stack

- Java 17
- Spring Boot 3
- Spring Security
- Resilience4j
- JWT (jjwt)
- Guava
- Maven

---

## 📁 Project Structure

api-gateway/
├── GatewayApplication.java
├── GatewayController.java
├── SecurityConfig.java
├── JWTFilter.java
├── JWTUtil.java
├── RoutingService.java
├── RateLimiter.java

backend-service/
├── BackendApplication.java
└── HelloController.java



---

## ▶️ Running the Project

### Start Backend Service

```bash
cd backend-service
mvn clean package
java -jar target/backend-0.0.1-SNAPSHOT.jar
Backend runs on:

arduino
Copy code
http://localhost:8081
Start API Gateway
bash
Copy code
cd api-gateway
mvn clean package
java -jar target/gateway-0.0.1-SNAPSHOT.jar
Gateway runs on:

arduino
Copy code
http://localhost:8080
🔑 Generating a JWT Token
java
Copy code
String token = JWTUtil.generateToken("user1");
System.out.println(token);
🧪 Testing
Authorized Request
bash
Copy code
GET http://localhost:8080/api/hello
Headers:

makefile
Copy code
Authorization: Bearer <your-jwt-token>
Response:

csharp
Copy code
Hello from backend service!
Unauthorized Request
Copy code
401 Unauthorized
Rate Limiting Test
Limit: 10 requests per minute

After exceeding limit:

bash
Copy code
429 Too Many Requests
Rate limit exceeded
Circuit Breaker Test
Stop backend service

Send request to gateway

Response:

arduino
Copy code
503 Service Unavailable
Service temporarily unavailable (circuit breaker open)
🎯 Learning Outcomes
API Gateway pattern

JWT-based stateless authentication

Rate limiting

Circuit breaker and fault tolerance

Microservices communication

🚀 Future Enhancements
Multiple backend routing

Redis-based rate limiting

Docker & Docker Compose

Kubernetes deployment

Monitoring with Prometheus & Grafana

👨‍💻 Author
Shifaa Nadaf
Graduate Student | Backend & Distributed Systems


