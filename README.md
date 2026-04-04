# 🏥 Healthcare Microservices System

A scalable **Spring Boot microservices architecture** with REST, gRPC, Kafka, PostgreSQL, and API Gateway.

---

## 🚀 Architecture Overview

This system consists of multiple independent services:

| Service               | Port                     | Description                                   |
| --------------------- | ------------------------ | --------------------------------------------- |
| **API Gateway**       | 4004                     | Central routing (Spring Cloud Gateway)        |
| **Patient Service**   | 4000                     | Handles patient CRUD + publishes Kafka events |
| **Billing Service**   | 4001 (REST), 9001 (gRPC) | Billing via gRPC                              |
| **Analytics Service** | 4002                     | Consumes Kafka events                         |
| **Auth Service**      | 4005                     | Authentication + JWT                          |
| **PostgreSQL**        | 5000                     | Database                                      |
| **Kafka**             | 9092                     | Event streaming                               |

---

## 🧱 Tech Stack

* **Java 21**
* **Spring Boot 3.x**
* **Spring Cloud Gateway**
* **Spring Data JPA**
* **PostgreSQL**
* **Apache Kafka**
* **gRPC + Protobuf**
* **Docker**

---
## 👨‍💻 Author

Prem Kumar 

---

## 🔗 System Flow

```text
Client → API Gateway → Patient Service → PostgreSQL
                           ↓
                        Kafka → Analytics Service
                           ↓
                    gRPC → Billing Service
                           ↓
                     Auth Service (JWT)
```

---

## 📦 Services Description

### 🧑‍⚕️ Patient Service

* CRUD operations for patients
* Publishes events to Kafka (`patient` topic)
* Uses PostgreSQL

---

### 💳 Billing Service

* gRPC server (`port 9001`)
* Creates billing accounts
* Communicates with Patient Service via gRPC

---

### 📊 Analytics Service

* Kafka consumer
* Processes patient events
* Logs analytics data

---

### 🔐 Auth Service

* JWT-based authentication
* Secure endpoints
* Uses PostgreSQL

---

### 🌐 API Gateway

* Central routing layer
* Routes:

  * `/api/patients/** → patient-service`
  * `/api-docs/patients → patient-service docs`

---

## 🐳 Docker Setup

### 🔧 Build All Services

```bash
mvn clean package -DskipTests
docker build -t patient-service:latest .
docker build -t billing-service:latest .
docker build -t analytics-service:latest .
docker build -t auth-service:latest .
docker build -t api-gateway:latest .
```

---

## 🌐 Create Network

```bash
docker network create internal
```

---

## 🐘 PostgreSQL

```bash
docker run -d \
--name patient-service-db \
--network internal \
-p 5000:5432 \
-e POSTGRES_DB=patientdb \
-e POSTGRES_USER=postgres \
-e POSTGRES_PASSWORD=root \
postgres:latest
```

---

## 🧵 Kafka

```bash
docker run -d \
--name kafka \
--network internal \
-p 9092:9092 \
-p 9094:9094 \
-e KAFKA_CFG_NODE_ID=0 \
-e KAFKA_CFG_PROCESS_ROLES=controller,broker \
-e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093,EXTERNAL://:9094 \
-e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://kafka:9092,EXTERNAL://localhost:9094 \
-e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=0@kafka:9093 \
-e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER \
-e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,EXTERNAL:PLAINTEXT,PLAINTEXT:PLAINTEXT \
bitnamilegacy/kafka:3.9.0
```

---

## 🚀 Run Services

### Patient Service

```bash
docker run -d \
--name patient-service \
--network internal \
-p 4000:4000 \
-e SERVER_PORT=4000 \
-e SPRING_DATASOURCE_URL=jdbc:postgresql://patient-service-db:5432/patientdb \
-e SPRING_DATASOURCE_USERNAME=postgres \
-e SPRING_DATASOURCE_PASSWORD=root \
-e BILLING_SERVICE_ADDRESS=billing-service \
-e BILLING_SERVICE_PORT=9001 \
-e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
patient-service:latest
```

---

### Billing Service

```bash
docker run -d \
--name billing-service \
--network internal \
-p 4001:4001 \
-p 9001:9001 \
billing-service:latest
```

---

### Analytics Service

```bash
docker run -d \
--name analytics-service \
--network internal \
-p 4002:4002 \
-e SERVER_PORT=4002 \
-e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
analytics-service:latest
```

---

### Auth Service

```bash
docker run -d \
--name auth-service \
--network internal \
-p 4005:4005 \
-e SERVER_PORT=4005 \
-e SPRING_DATASOURCE_URL=jdbc:postgresql://patient-service-db:5432/patientdb \
-e SPRING_DATASOURCE_USERNAME=postgres \
-e SPRING_DATASOURCE_PASSWORD=root \
-e JWT_SECRET=my-super-secure-key-which-is-at-least-32-characters \
auth-service:latest
```

---

### API Gateway

```bash
docker run -d \
--name api-gateway \
--network internal \
-p 4004:4004 \
-e SERVER_PORT=4004 \
api-gateway:latest
```

---

## 🌍 API Access

| Endpoint                                  | Description             |
| ----------------------------------------- | ----------------------- |
| `http://localhost:4004/api/patients`      | Patient API via Gateway |
| `http://localhost:4004/api-docs/patients` | Swagger docs            |
| `http://localhost:4000`                   | Direct patient-service  |
| `http://localhost:4005`                   | Auth service            |

---

## 🧪 Testing Flow

1. Create patient via Gateway
2. Event sent to Kafka
3. Analytics service consumes event
4. Billing service triggered via gRPC

---

## 📁 Project Structure

```text
root/
 ├── patient-service/
 ├── billing-service/
 ├── analytics-service/
 ├── auth-service/
 ├── api-gateway/
```

---

## 🔮 Future Improvements

* Add Service Discovery (Eureka)
* Add Config Server
* Add Kubernetes deployment
* Add CI/CD pipeline

---

## ⭐ Conclusion

This project demonstrates a **production-style microservices architecture** with:

* Event-driven communication (Kafka)
* Inter-service communication (gRPC)
* Centralized routing (Gateway)
* Secure authentication (JWT)
* Containerized deployment (Docker)

---


