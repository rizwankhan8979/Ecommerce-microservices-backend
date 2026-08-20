# 🛒 Enterprise E-Commerce Microservices Backend

A production-ready, highly scalable, and distributed **E-Commerce Microservices System** built using **Java 17**, **Spring Boot 3**, and **Spring Cloud**. 

This system demonstrates real-world software engineering practices including **Service Discovery (Eureka)**, **Centralized API Gateway Pattern**, **JWT-based Reactive Security**, **Declarative Inter-Service Communication (OpenFeign)**, **Razorpay Payment Integration**, **Async Email Notifications**, and **Real-time Observability (Spring Boot Admin)**.

---

## 📸 Architecture & Data Flow Diagram

```
                                    +-----------------------+
                                    |   React 19 Frontend   |
                                    +-----------+-----------+
                                                | HTTP Requests
                                                v
                                    +-----------------------+
                                    |   API Gateway Server  | (Port: 3333)
                                    | (JWT Filter & Routing)|
                                    +-----------+-----------+
                                                |
               +--------------------------------+--------------------------------+
               |                                |                                |
               v                                v                                v
    +--------------------+            +--------------------+            +--------------------+
    |    User Service    |            |  Product Service   |            |   Order Service    |
    | (Spring Security6) |            | (Inventory Catalog)|            | (Order Management) |
    +----------+---------+            +--------------------+            +----------+---------+
               |                                                                   |
               |                                                                   v
               |                                                        +--------------------+
               |                                                        |  Order Item Service|
               |                                                        | (Item Persistence) |
               |                                                        +--------------------+
               |                                                                   |
               |                                                                   v
               |                                                        +--------------------+
               |                                                        |  Payment Gateway   |
               |                                                        |   (Razorpay SDK)   |
               |                                                        +----------+---------+
               |                                                                   |
               v                                                                   v
    +----------------------------------------------------------------------------------------+
    |                         Notification Service (JavaMailSender)                          |
    +----------------------------------------------------------------------------------------+

                        +-------------------+       +-------------------+
                        |   Eureka Server   |       |   Admin Server    |
                        | (Port: 8761 - SD) |       | (Port: 1111 - Metrics)
                        +-------------------+       +-------------------+
```

---

## 🌟 Core Technical Architecture & Design Decisions Explained

### 1. Centralized API Gateway & Security (`ApiGatewayServer` - Port 3333)
* **Why API Gateway Pattern?** Instead of exposing multiple microservice endpoints directly to the frontend, all traffic enters through a single entry point. This eliminates CORS complexities, centralizes logging, and enforces security.
* **Custom Reactive JWT Gateway Filter (`JwtGatewayFilter`)**:
  * Intercepts incoming HTTP requests in a non-blocking reactive pipeline (`ServerWebExchange`).
  * Validates JWT Signature and expiration using `jjwt`.
  * **Role-Based Access Control (RBAC)**: Checks user roles (`ROLE_ADMIN` vs `ROLE_USER`) against path matchers (`AntPathMatcher`) before granting access to sensitive routes.
  * **Header Mutation / Context Propagation**: Automatically extracts claims (`email`, `userId`, `role`) from the token and injects custom headers (`X-User-Id`, `X-User-Email`, `X-User-Role`) down to downstream microservices, keeping downstream services stateless and decoupled from JWT validation logic.

### 2. Service Discovery & Registration (`EurekaServer` - Port 8761)
* **Dynamic Service Location**: Services register dynamically with Netflix Eureka Server upon startup.
* **Client-Side Load Balancing**: Services resolve each other by application name (e.g., `lb://USER-SERVICE`, `lb://PRODUCT-SERVICE`) instead of hardcoding IP addresses or ports, ensuring horizontal scaling capability.

### 3. User Authentication & Security (`user-service`)
* **Spring Security 6 Integration**: Implements custom `UserDetailsService`, `PasswordEncoder` (BCrypt), and JWT Token Provider (`JwtService`).
* **OTP Email Verification Flow**: Generates secure One-Time Passwords (OTPs) stored in MySQL with expiration timestamps. Integrates with `NotificationService` via OpenFeign to send verification codes during user registration and password reset workflows.

### 4. Distributed Order Placement & Inter-Service Orchestration (`order-service`)
* **Declarative REST Clients (`OpenFeign`)**: Eliminates boilerplate `RestTemplate` code by defining clean Java interfaces annotated with `@FeignClient`.
* **Step-by-Step Order Lifecycle**:
  1. **User Validation**: Order service calls `UserClient` to verify customer existence and fetch contact details.
  2. **Product & Stock Verification**: Iterates over requested items and invokes `ProductClient` to retrieve real-time pricing and stock data.
  3. **Order Item Creation**: Calls `OrderItemClient` to persist itemized order breakdown.
  4. **Cost Aggregation**: Calculates final invoice total dynamically.
  5. **Payment Order Initiation**: Triggers `PaymentClient` to create a Razorpay transaction receipt.

### 5. Real-Time Payment Gateway Integration (`paymentGateway`)
* **Razorpay Java SDK Integration**: Uses official `RazorpayClient` to create digital payment orders with transaction receipts (`txn_<UUID>`) in INR.
* **Bi-directional Status Sync**: Upon payment callback/webhook, updates payment status in `PaymentRepository` and invokes `orderClient.updateOrderStatus(orderId, "CONFIRMED")` to synchronously update the order state.
* **Instant Email Receipts**: Triggers automated HTML payment receipts via `EmailService`.

### 6. Centralized Async Notification Engine (`NotificationService`)
* **JavaMailSender Engine**: Configured with SMTP parameters for asynchronous dispatch of HTML emails.
* **Decoupled Architecture**: Serves as a utility service for both `user-service` (OTP dispatch) and `paymentGateway` (transaction success receipts).

### 7. Microservice Monitoring & Observability (`AdminServer` - Port 1111)
* **Spring Boot Admin & Actuator**: Provides real-time cluster health status, JVM metrics (heap memory, GC pause times, thread counts), environment properties, and HTTP trace logs across all active microservices.

---

## 🗄️ Database Architecture (Database-Per-Service Pattern)

To guarantee high scalability and domain isolation, each microservice maintains its own dedicated database instance:

* `user_db`: Stores user credentials, roles (`ROLE_USER`, `ROLE_ADMIN`), and OTP tokens.
* `product_db`: Stores product catalog, stock inventory, prices, and categories.
* `order_db`: Stores main order details, order status (`Pending`, `CONFIRMED`, `CANCELLED`), and timestamps.
* `order_item_db`: Stores line items associated with orders.
* `payment_db`: Stores Razorpay `order_id`, `payment_id`, amount, status (`CREATED`, `SUCCESS`, `FAILED`), and timestamps.

---

## 📌 Complete API Endpoint Reference (via Gateway `http://localhost:3333`)

### 🔐 Auth & User Endpoints (`user-service`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/user/registernormaluser` | Public | Register a new customer |
| `POST` | `/user/registeradminuser` | Admin | Register an admin user |
| `POST` | `/user/login` | Public | Authenticate user & return JWT token |
| `POST` | `/user/send-otp` | Public | Trigger OTP email for registration |
| `POST` | `/user/forgot-password/request` | Public | Initiate password reset OTP |

### 📦 Product Endpoints (`product-service`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/product/getall` | Public | List all available products |
| `GET` | `/product/get/{id}` | Public | Fetch product by ID |
| `POST` | `/product/add` | `ROLE_ADMIN` | Add new product to inventory |
| `PUT` | `/product/update/{id}` | `ROLE_ADMIN` | Update existing product |
| `DELETE` | `/product/delete/{id}` | `ROLE_ADMIN` | Remove product |

### 🛒 Order Endpoints (`order-service`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/order/place` | `ROLE_USER` / `ROLE_ADMIN` | Place new order with items |
| `GET` | `/order/user/{userId}` | `ROLE_USER` / `ROLE_ADMIN` | Get order history by User ID |
| `GET` | `/order/getall` | `ROLE_ADMIN` | Get all platform orders |
| `PUT` | `/order/update-status/{id}` | `ROLE_ADMIN` / Service | Update order status |

### 💳 Payment Endpoints (`paymentGateway`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/payment/create-order` | Authenticated | Create Razorpay order |
| `POST` | `/api/payment/update-status` | Authenticated | Update payment status & sync order |

---

## 💻 Local Setup & Installation Guide

### Prerequisites
* **Java 17 JDK**
* **Apache Maven 3.8+**
* **MySQL Database Server** (Running on `localhost:3306`)

### Step-by-Step Execution:

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/rizwankhan8979/Ecommerce-microservices-backend.git
   cd Ecommerce-microservices-backend
   ```

2. **Configure Database Credentials**:
   Ensure MySQL database schemas exist and update credentials in `application.properties` files under each service if necessary.

3. **Launch Microservices in Order**:

   * **1. Service Registry (Eureka)**:
     ```bash
     cd EurekaServer && mvn spring-boot:run
     ```
     *(Verify at `http://localhost:8761`)*

   * **2. Admin Monitoring Server**:
     ```bash
     cd AdminServer && mvn spring-boot:run
     ```
     *(Verify at `http://localhost:1111`)*

   * **3. Core Business Services**:
     ```bash
     # Run each service in separate terminal windows:
     cd user-service && mvn spring-boot:run
     cd product-service && mvn spring-boot:run
     cd order-service && mvn spring-boot:run
     cd order-item-service && mvn spring-boot:run
     cd paymentGateway && mvn spring-boot:run
     cd NotificationService && mvn spring-boot:run
     ```

   * **4. API Gateway**:
     ```bash
     cd ApiGatewayServer && mvn spring-boot:run
     ```
     *(Access points through Gateway at `http://localhost:3333`)*

---
