Enterprise E-Commerce Microservices Backend

A production-ready, highly scalable, and distributed E-Commerce Microservices System built using Java 17, Spring Boot, and Spring Cloud. 

This system demonstrates real-world software engineering practices including Service Discovery (Eureka), Centralized API Gateway Pattern, JWT-based Reactive Security, Declarative Inter-Service Communication (OpenFeign), Razorpay Payment Integration, Async Email Notifications, and Real-time Observability (Spring Boot Admin).

Architecture & Data Flow Diagram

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
