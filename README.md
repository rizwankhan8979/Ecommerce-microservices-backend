# 🛒 E-Commerce Microservices Backend

A scalable, fault-tolerant, and distributed **E-Commerce Backend System** built using **Java 17**, **Spring Boot 3**, and **Spring Cloud Microservices Architecture**. It features dynamic service discovery, centralized API Gateway with custom reactive JWT authentication, Razorpay payment processing, and automated email notifications.

---

## 🏗️ Architecture Overview

```
                        +----------------------+
                        |   React Frontend     |
                        +----------+-----------+
                                   |
                                   v
                        +----------------------+
                        |   API Gateway        | (Port: 3333)
                        | (JWT Auth & Routing) |
                        +----------+-----------+
                                   |
           +-----------------------+-----------------------+
           |                       |                       |
           v                       v                       v
  +------------------+    +------------------+    +------------------+
  |   User Service   |    | Product Service  |    |  Order Service   |
  |  (Auth, JWT, OTP)|    | (Catalog & Stock)|    | (Cart & Checkout)|
  +--------+---------+    +------------------+    +--------+---------+
           |                                               |
           |                                               v
           |                                      +------------------+
           |                                      |Payment Service   |
           |                                      | (Razorpay SDK)   |
           |                                      +--------+---------+
           |                                               |
           v                                               v
  +------------------------------------------------------------------+
  |              Notification Service (JavaMailSender)               |
  +------------------------------------------------------------------+

                         +-------------------+
                         |   Eureka Server   | (Port: 8761 - Service Registry)
                         +-------------------+
                         |   Admin Server    | (Port: 1111 - Health & Metrics)
                         +-------------------+
```

---

## 🚀 Key Microservices Breakdown

| Service Name | Port | Key Features |
| :--- | :--- | :--- |
| **EurekaServer** | `8761` | Centralized Service Registry & Dynamic Service Discovery (`@EnableEurekaServer`) |
| **ApiGatewayServer** | `3333` | Central entry point, Reactive CORS, Custom `JwtGatewayFilter` RBAC & Request Header Mutation |
| **AdminServer** | `1111` | Real-time health monitoring & cluster metrics via Spring Boot Admin & Actuator |
| **user-service** | Dynamic | User & Admin Registration, Spring Security 6 + JWT auth, OTP Email verification |
| **product-service** | Dynamic | Inventory catalog management, search, and role-protected CRUD APIs |
| **order-service** | Dynamic | Distributed order placement lifecycle, cost computation, and OpenFeign inter-service orchestration |
| **order-item-service**| Dynamic | Line-item order breakdown management and persistence |
| **paymentGateway** | Dynamic | Razorpay Java SDK integration, transaction receipt generation, and order status sync |
| **NotificationService**| Dynamic | Centralized Async Email delivery for OTP and payment confirmation receipts |

---

## 🛠️ Tech Stack & Dependencies

* **Core & Framework**: Java 17, Spring Boot 3.2.3 / 3.5.5
* **Spring Cloud**:
  * **Spring Cloud Netflix Eureka Client/Server** (Service Registry)
  * **Spring Cloud Gateway** (Reactive Gateway Filter)
  * **Spring Cloud OpenFeign** (Declarative REST Clients)
* **Security & Authentication**: Spring Security 6, JJWT (`io.jsonwebtoken 0.12.3`), Role-Based Access Control (`ROLE_ADMIN`, `ROLE_USER`)
* **Database & Persistence**: MySQL Database, Spring Data JPA, Hibernate ORM
* **Payment Gateway**: Razorpay Java SDK (`1.4.8`)
* **Notifications**: Spring Starter Mail (`JavaMailSender` SMTP)
* **Monitoring & Actuator**: Spring Boot Admin (`de.codecentric 3.2.3`), Spring Boot Actuator

---

## 🔒 Centralized Gateway Security & RBAC

The API Gateway intercepts all requests and enforces authentication & role permissions before forwarding traffic to downstream services:

* **Public Routes**: `/user/login`, `/user/registernormaluser`, `/user/send-otp`, `/product/getall`, `/product/get/**`
* **Admin Protected Routes**: `/product/add`, `/product/update/**`, `/product/delete/**`, `/user/getall`, `/order/getall`
* **Authenticated User Routes**: `/order/place`, `/order/user/**`, `/api/payment/**`
* **Header Enrichment**: Gateway extracts JWT claims and appends headers down the chain:
  * `X-User-Id`
  * `X-User-Email`
  * `X-User-Role`

---

## 💻 How to Run Locally

### 1. Prerequisites
* **Java 17** installed
* **Maven 3.8+** installed
* **MySQL Server** running on `localhost:3306`

### 2. Startup Sequence
Run services in the following order:

```bash
# 1. Start Eureka Registry
cd EurekaServer && mvn spring-boot:run

# 2. Start Admin Server
cd AdminServer && mvn spring-boot:run

# 3. Start Core Services
cd user-service && mvn spring-boot:run
cd product-service && mvn spring-boot:run
cd order-service && mvn spring-boot:run
cd order-item-service && mvn spring-boot:run
cd paymentGateway && mvn spring-boot:run
cd NotificationService && mvn spring-boot:run

# 4. Start API Gateway
cd ApiGatewayServer && mvn spring-boot:run
```

---

## 📌 Main API Routes (via Gateway `http://localhost:3333`)

* **User Auth**: `POST /user/login`, `POST /user/registernormaluser`, `POST /user/send-otp`
* **Products**: `GET /product/getall`, `POST /product/add`
* **Orders**: `POST /order/place`, `GET /order/user/{userId}`
* **Payments**: `POST /api/payment/create-order`, `POST /api/payment/update-status`

---
