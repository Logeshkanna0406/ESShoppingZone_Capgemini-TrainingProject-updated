# 🛒 EShoppingZone – Distributed E-Commerce Microservices Platform

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot 3.3.4](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Cloud 2023.0.3](https://img.shields.io/badge/Spring%20Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-cloud)
[![MySQL 8.0](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![RabbitMQ 3.13](https://img.shields.io/badge/RabbitMQ-3.13-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)](https://www.rabbitmq.com/)
[![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)

---

## 📖 Table of Contents
1. [🌟 Project Overview & Core Concept](#-project-overview--core-concept)
2. [🏗️ Microservices Architecture & Ecosystem](#️-microservices-architecture--ecosystem)
3. [🧩 Directory of the 15 Microservices](#-directory-of-the-15-microservices)
4. [🔄 Complete End-to-End System Workflows](#-complete-end-to-end-system-workflows)
   - [Workflow 1: User Authentication & Role-Based Access Control](#workflow-1-user-authentication--role-based-access-control-rbac)
   - [Workflow 2: Product Catalog, Categories, Ratings & Wishlist](#workflow-2-product-catalog-categories-ratings--wishlist)
   - [Workflow 3: Smart Shopping Cart & Coupon Discount Engine](#workflow-3-smart-shopping-cart--coupon-discount-engine)
   - [Workflow 4: Checkout & Dual-Wallet Split Settlement Engine](#workflow-4-checkout--dual-wallet-split-settlement-engine)
   - [Workflow 5: Order State Machine & Live Delivery Tracking](#workflow-5-order-state-machine--live-delivery-tracking)
   - [Workflow 6: Automated Product Returns & Instant Refund Engine](#workflow-6-automated-product-returns--instant-refund-engine)
   - [Workflow 7: Event-Driven Async Notifications & Sales Analytics](#workflow-7-event-driven-async-notifications--sales-analytics)
   - [Workflow 8: Customer Support Tickets & Self-Service Invoices](#workflow-8-customer-support-tickets--self-service-invoices)
5. [🗄️ Database Directory & Port Reference](#️-database-directory--port-reference)
6. [🔑 Pre-Seeded Demo Credentials](#-pre-seeded-demo-credentials)
7. [🚀 Step-by-Step Setup & How to Run](#-step-by-step-setup--how-to-run)
   - [Prerequisites](#prerequisites)
   - [Option A: One-Click Startup via PowerShell Script](#option-a-one-click-startup-via-powershell-script-recommended)
   - [Option B: Run via IDE (Spring Tool Suite / IntelliJ / Eclipse)](#option-b-run-via-ide-spring-tool-suite--intellij--eclipse)
   - [Option C: Run with Docker Compose](#option-c-run-with-docker-compose)
8. [📚 API Documentation (Swagger OpenAPI 3) & Postman](#-api-documentation-swagger-openapi-3--postman)
9. [❓ Troubleshooting & FAQ](#-troubleshooting--faq)

---

## 🌟 Project Overview & Core Concept

**EShoppingZone** is an enterprise-scale, production-ready e-commerce platform built on a distributed **Microservices Architecture**. 

### 💡 What is the core concept?
Traditional monolithic e-commerce platforms bundle catalog, payments, orders, notifications, and user management into a single large application. If one part fails or requires maintenance, the entire application risks downtime.

**EShoppingZone divides the entire shopping ecosystem into 15 isolated, single-responsibility microservices**:
* **Database-per-Service Isolation**: Each service owns its dedicated MySQL database schema (`eshopping_*`), ensuring zero direct database coupling.
* **Synchronous REST Communication**: Services communicate synchronously via **Spring Cloud OpenFeign** clients with built-in resilience.
* **Asynchronous Event-Driven Messaging**: High-throughput events (e.g., `order.created`, `order.delivered`, `refund.processed`) are published over **RabbitMQ Topic Exchanges** (`eshopping.events`), allowing notifications and analytics to process data in the background without blocking the customer.
* **Dual-Wallet & Split-Payment Settlement**: A double-entry financial ledger handles customer debit, multi-merchant split payout, and instant wallet refunds upon order cancellation or return.
* **Multi-Role Portals**: Dedicated experiences for **Customers**, **Merchants**, **Administrators**, and **Delivery Agents**.

---

## 🏗️ Microservices Architecture & Ecosystem

```
                                  ┌─────────────────────────────────┐
                                  │   Web Browser / Client Devices  │
                                  └────────────────┬────────────────┘
                                                   │
                                                   ▼
                         ┌─────────────────────────────────────────────────────┐
                         │              API Gateway (Port 8080)                │
                         │        [Spring Cloud Gateway & Route Dispatcher]    │
                         └───────────┬─────────────────────────────┬───────────┘
                                     │                             │
                                     ▼                             ▼
         ┌───────────────────────────────────┐    ┌──────────────────────────────────┐
         │   Eureka Discovery (Port 8761)    │    │    Config Server (Port 8888)     │
         └───────────────────────────────────┘    └──────────────────────────────────┘
                                     │
     ┌──────────────┬──────────────┬─┴────────────┬──────────────┬──────────────┐
     ▼              ▼              ▼              ▼              ▼              ▼
┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐
│  Profile   │ │  Product   │ │    Cart    │ │   Order    │ │   Wallet   │ │Notification│
│(Port 8081) │ │(Port 8082) │ │(Port 8083) │ │(Port 8084) │ │(Port 8085) │ │(Port 8086) │
└────────────┘ └────────────┘ └────────────┘ └─────┬──────┘ └─────┬──────┘ └────────────┘
    ▲              ▲                             │              ▲
    │              │             (RabbitMQ Topic │              │ (Feign Refund)
    │              │              eshopping.     │              │
    │              │               events)       ▼              │
    │              │             ┌─────────────────────────┐    │
    │              │             │  Return Service (8090)  ├────┘
    │              │             └─────────────────────────┘
    │              ├──────────────┬──────────────┐
    │              ▼              ▼              ▼
┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐
│   Review   │ │  Wishlist  │ │   Coupon   │ │ Analytics  │ │  Website   │
│(Port 8087) │ │(Port 8088) │ │(Port 8089) │ │(Port 8091) │ │(Port 8000) │
└────────────┘ └────────────┘ └────────────┘ └────────────┘ └────────────┘
```

---

## 🧩 Directory of the 15 Microservices

| # | Microservice | Port | Database / Type | Responsibility |
|---|---|:---:|---|---|
| 1 | **`discovery-service`** | `8761` | Netflix Eureka Server | Service Registry, dynamic service discovery & heartbeat health monitoring. |
| 2 | **`config-server`** | `8888` | Spring Cloud Config | Centralized configuration management repository across environments. |
| 3 | **`api-gateway`** | `8080` | Spring Cloud Gateway | Central entrance reverse proxy, dynamic route dispatching & security bridge. |
| 4 | **`profile-service`** | `8081` | `eshopping_profile` | User registration, login, BCrypt password hashing, JWT tokens, RBAC roles, addresses, and customer support tickets. |
| 5 | **`product-service`** | `8082` | `eshopping_product` | Product catalog, multi-level category taxonomy, inventory stock management, and merchant listings. |
| 6 | **`cart-service`** | `8083` | `eshopping_cart` | Persistent shopping cart items with real-time stock and price synchronization. |
| 7 | **`order-service`** | `8084` | `eshopping_order` | Order placement, state machine progression (`ORDERED` ➔ `SHIPPED` ➔ `DELIVERED`), invoice generation, and event publishing. |
| 8 | **`wallet-service`** | `8085` | `eshopping_wallet` | Dual e-wallet ledger, customer top-up, atomic checkout debits, merchant payouts, and instant refunds. |
| 9 | **`notification-service`** | `8086` | `eshopping_notification` | RabbitMQ event listener, real-time customer and merchant notification generation, and unread badge tracker. |
| 10 | **`review-service`** | `8087` | `eshopping_review` | Product ratings (1–5 stars), customer text reviews, and verified merchant replies. |
| 11 | **`wishlist-service`** | `8088` | `eshopping_wishlist` | Customer saved-for-later items and 1-click move-to-cart functionality. |
| 12 | **`coupon-service`** | `8089` | `eshopping_coupon` | Promo discount engine, percentage/flat discounts, minimum spend thresholds, and maximum discount caps. |
| 13 | **`return-service`** | `8090` | `eshopping_return` | Post-delivery return requests, reason categorization, admin review approval, and automated wallet refund trigger. |
| 14 | **`analytics-service`** | `8091` | `eshopping_analytics` | Asynchronous business intelligence, sales telemetry, revenue reporting, and event logging. |
| 15 | **`website-controller`** | `8000` | Thymeleaf Web Portal | Server-side rendered frontend UI providing dedicated dashboards for Customer, Merchant, Admin, and Delivery roles. |

---

## 🔄 Complete End-to-End System Workflows

### Workflow 1: User Authentication & Role-Based Access Control (RBAC)

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Web as website-controller (8000)
    participant Profile as profile-service (8081)
    participant DB as eshopping_profile

    User->>Web: Enter Email & Password (Login Form)
    Web->>Profile: POST /api/auth/login
    Profile->>DB: Query User & Verify BCrypt Password
    DB-->>Profile: Return User Record & Assigned Roles
    Profile-->>Web: Generate Signed JWT Token & Return ProfileDTO
    Web-->>User: Create Secure Session & Route to Role-Specific Dashboard
```

* Supported Roles:
  * `CUSTOMER`: Browse catalog, manage cart, apply coupons, pay via wallet, track deliveries, submit reviews, and request returns.
  * `MERCHANT`: Add/edit products, track sales revenue, view ledger payouts, and reply to customer reviews.
  * `ADMIN`: Manage user accounts, create promo coupons, assign delivery agents, oversee system analytics, and approve return requests.
  * `DELIVERY_AGENT`: View assigned shipments and transition order status (`ORDERED` ➔ `SHIPPED` ➔ `DELIVERED`).

---

### Workflow 2: Product Catalog, Categories, Ratings & Wishlist

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Web as website-controller (8000)
    participant Product as product-service (8082)
    participant Review as review-service (8087)
    participant Wishlist as wishlist-service (8088)

    Customer->>Web: Browse Catalog / Search Products
    Web->>Product: GET /api/products/search & GET /api/categories
    Web->>Review: GET /api/reviews/product/{id} (Average Rating & Reviews)
    Web->>Wishlist: GET /api/wishlists/customer/{id}/contains?productId={id}
    Web-->>Customer: Display Product Details with Dynamic Stock, Ratings & Wishlist Toggle
```

---

### Workflow 3: Smart Shopping Cart & Coupon Discount Engine

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Cart as cart-service (8083)
    participant Product as product-service (8082)
    participant Coupon as coupon-service (8089)

    Customer->>Cart: POST /api/cart/items (Add Item)
    Cart->>Product: GET /api/products/{id} (Real-time Price & Stock Validation)
    Cart-->>Customer: Return Updated Cart Total
    Customer->>Coupon: POST /api/coupons/validate?code=SAVE20&orderAmount=X
    Coupon-->>Customer: Return Valid Discount Amount & Final Payable Sum
```

---

### Workflow 4: Checkout & Dual-Wallet Split Settlement Engine

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Web as website-controller (8000)
    participant Order as order-service (8084)
    participant Wallet as wallet-service (8085)
    participant Rabbit as RabbitMQ (eshopping.events)

    Customer->>Web: Choose Payment Method (Wallet / COD) & Click "Place Order"
    Web->>Order: POST /api/orders (CreateOrderRequestDto)
    alt Payment Method: WALLET
        Order->>Wallet: POST /api/wallets/pay (Debit Customer, Credit Multi-Merchants)
        alt Sufficient Balance
            Wallet->>Wallet: Atomic Ledger Debit Customer
            Wallet->>Wallet: Credit Respective Merchant Accounts
            Wallet-->>Order: 200 OK (Payment Success)
        else Insufficient Balance
            Wallet-->>Order: 402 Payment Required
            Order-->>Web: Throw Payment Exception (Prompt Top-up or COD)
        end
    end
    Order->>Rabbit: Publish Event "order.created"
    Order-->>Web: Return OrderDTO & Confirmation
    Web-->>Customer: Display Order Confirmation & Live Tracking
```

---

### Workflow 5: Order State Machine & Live Delivery Tracking

```mermaid
stateDiagram-v2
    [*] --> ORDERED : Order Placed (COD or Wallet Paid)
    ORDERED --> SHIPPED : Delivery Agent picks up shipment
    ORDERED --> CANCELLED : Customer cancels order before dispatch
    CANCELLED --> REFUNDED : Auto-credit refund to Customer Wallet
    SHIPPED --> DELIVERED : Doorstep handover completed
    DELIVERED --> [*]
    REFUNDED --> [*]
```

---

### Workflow 6: Automated Product Returns & Instant Refund Engine

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Web as website-controller (8000)
    participant Return as return-service (8090)
    participant Wallet as wallet-service (8085)
    actor Admin

    Customer->>Web: Submit Return Request (Delivered Order Item)
    Web->>Return: POST /api/returns (Reason & Comments)
    Admin->>Return: PUT /api/returns/{id}/status (Status: APPROVED)
    Return->>Wallet: POST /api/wallets/refund (Trigger Instant Wallet Credit)
    Wallet-->>Return: Refund Processed Successfully
    Return-->>Web: Status updated to REFUNDED
    Web-->>Customer: Instant In-App Alert & Updated Wallet Balance
```

---

### Workflow 7: Event-Driven Async Notifications & Sales Analytics

```mermaid
sequenceDiagram
    autonumber
    participant Order as order-service (8084)
    participant Rabbit as RabbitMQ Topic Exchange (eshopping.events)
    participant NotifQueue as eshopping.notifications.queue
    participant AnalyticsQueue as eshopping.analytics.queue
    participant Notif as notification-service (8086)
    participant Analytics as analytics-service (8091)

    Order->>Rabbit: Publish Domain Event (order.created / order.shipped / order.delivered)
    Rabbit->>NotifQueue: Route to Notification Queue
    Rabbit->>AnalyticsQueue: Route to Analytics Queue
    NotifQueue->>Notif: Create in-app notification & update badge count
    AnalyticsQueue->>Analytics: Record event telemetry & update sales dashboards
```

---

### Workflow 8: Customer Support Tickets & Self-Service Invoices

* **Support Tickets (`profile-service`)**: Customers can create helpdesk tickets categorized by *Order Issue, Payment Issue, Product Query, Delivery, or General*. Administrators review and reply directly from the Admin Portal.
* **Self-Service Invoices (`order-service` & `website-controller`)**: Customers and Merchants can download or print professional HTML invoice receipts complete with tax breakdowns, shipping addresses, and payment references.

---

## 🗄️ Database Directory & Port Reference

| Service Name | Port | MySQL Database Schema | Purpose & Swagger Docs |
|---|:---:|---|---|
| **`discovery-service`** | `8761` | Eureka Server | [Eureka Dashboard](http://localhost:8761) |
| **`config-server`** | `8888` | Config Repository | Centralized Spring Cloud Config |
| **`api-gateway`** | `8080` | Route Dispatcher | Reverse Proxy for `/api/**` |
| **`profile-service`** | `8081` | `eshopping_profile` | [Swagger UI](http://localhost:8081/swagger-ui.html) |
| **`product-service`** | `8082` | `eshopping_product` | [Swagger UI](http://localhost:8082/swagger-ui.html) |
| **`cart-service`** | `8083` | `eshopping_cart` | [Swagger UI](http://localhost:8083/swagger-ui.html) |
| **`order-service`** | `8084` | `eshopping_order` | [Swagger UI](http://localhost:8084/swagger-ui.html) |
| **`wallet-service`** | `8085` | `eshopping_wallet` | [Swagger UI](http://localhost:8085/swagger-ui.html) |
| **`notification-service`** | `8086` | `eshopping_notification` | [Swagger UI](http://localhost:8086/swagger-ui.html) |
| **`review-service`** | `8087` | `eshopping_review` | [Swagger UI](http://localhost:8087/swagger-ui.html) |
| **`wishlist-service`** | `8088` | `eshopping_wishlist` | [Swagger UI](http://localhost:8088/swagger-ui.html) |
| **`coupon-service`** | `8089` | `eshopping_coupon` | [Swagger UI](http://localhost:8089/swagger-ui.html) |
| **`return-service`** | `8090` | `eshopping_return` | [Swagger UI](http://localhost:8090/swagger-ui.html) |
| **`analytics-service`** | `8091` | `eshopping_analytics` | [Swagger UI](http://localhost:8091/swagger-ui.html) |
| **`website-controller`** | `8000` | Frontend UI Web Portal | [Access Web Portal](http://localhost:8000) |

---

## 🔑 Pre-Seeded Demo Credentials

All test accounts come pre-configured in the database with the default password: **`Password@123`**

| Role | Email | Password | Pre-seeded Details |
|---|---|---|---|
| 🧑 **Customer 1** | `customer1@example.com` | `Password@123` | Rahul Sharma (Has pre-seeded addresses & initial wallet balance) |
| 👩 **Customer 2** | `customer2@example.com` | `Password@123` | Priya Patel (Active customer account) |
| 🏪 **Merchant** | `merchant@example.com` | `Password@123` | Apex Retailers Pvt Ltd (Seller ID: 3) |
| 👑 **Administrator** | `admin@example.com` | `Password@123` | Super Admin (Full management, coupon engine & agent assignment) |
| 🚚 **Delivery Agent** | `delivery@example.com` | `Password@123` | Vikram Singh (Delivery Agent ID: 5) |

---

## 🚀 Step-by-Step Setup & How to Run

### Prerequisites
* **Java 17 or higher** installed and configured in `PATH`
* **Apache Maven 3.9+**
* **MySQL 8.0+** running on port `3306` (Databases are auto-created with `createDatabaseIfNotExist=true`)
* **RabbitMQ 3.13+** running on port `5672` (Management console on `15672`)
* *(Optional)* **Docker & Docker Desktop**

---

### Option A: One-Click Startup via PowerShell Script (Recommended)

1. **Build the entire multi-module Maven project:**
   ```powershell
   mvn clean install -DskipTests
   ```

2. **Launch all 15 microservices in the correct dependency order:**
   ```powershell
   .\start-services.ps1
   ```
   *(This launches each microservice in its own named console window, pausing between infrastructure and business services to allow Eureka and Config Server to initialize).*

3. **To stop all running microservices:**
   ```powershell
   .\stop-services.ps1
   ```

4. **Access the Web Application:**
   * Open: **[http://localhost:8000](http://localhost:8000)** (Web Portal)
   * Open: **[http://localhost:8761](http://localhost:8761)** (Eureka Registry)

---

### Option B: Run via IDE (Spring Tool Suite / IntelliJ / Eclipse)

1. **Import the Project:**
   * In STS/Eclipse: **File** &rarr; **Import** &rarr; **Maven** &rarr; **Existing Maven Projects**.
   * Select root folder `ESShoppingZone_Capgemini-TrainingProject-updated`.
   * Check all 15 submodules and click **Finish**.

2. **Start the microservices in this exact sequence:**
   1. `DiscoveryServiceApplication` (Port 8761)
   2. `ConfigServerApplication` (Port 8888)
   3. `ProfileServiceApplication` (Port 8081)
   4. `ProductServiceApplication` (Port 8082)
   5. `CartServiceApplication` (Port 8083)
   6. `WalletServiceApplication` (Port 8085)
   7. `OrderServiceApplication` (Port 8084)
   8. `NotificationServiceApplication` (Port 8086)
   9. `ReviewServiceApplication` (Port 8087)
   10. `WishlistServiceApplication` (Port 8088)
   11. `CouponServiceApplication` (Port 8089)
   12. `ReturnServiceApplication` (Port 8090)
   13. `AnalyticsServiceApplication` (Port 8091)
   14. `ApiGatewayApplication` (Port 8080)
   15. `WebsiteControllerApplication` (Port 8000)

---

### Option C: Run with Docker Compose

Run the entire platform including MySQL and RabbitMQ with a single command:
```bash
docker compose up --build
```
To shut down containers and networks:
```bash
docker compose down
```

---

## 📚 API Documentation (Swagger OpenAPI 3) & Postman

### Interactive Swagger UI Endpoints
* **Profile Service**: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
* **Product Service**: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)
* **Cart Service**: [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html)
* **Order Service**: [http://localhost:8084/swagger-ui.html](http://localhost:8084/swagger-ui.html)
* **Wallet Service**: [http://localhost:8085/swagger-ui.html](http://localhost:8085/swagger-ui.html)
* **Notification Service**: [http://localhost:8086/swagger-ui.html](http://localhost:8086/swagger-ui.html)
* **Review Service**: [http://localhost:8087/swagger-ui.html](http://localhost:8087/swagger-ui.html)
* **Wishlist Service**: [http://localhost:8088/swagger-ui.html](http://localhost:8088/swagger-ui.html)
* **Coupon Service**: [http://localhost:8089/swagger-ui.html](http://localhost:8089/swagger-ui.html)
* **Return Service**: [http://localhost:8090/swagger-ui.html](http://localhost:8090/swagger-ui.html)
* **Analytics Service**: [http://localhost:8091/swagger-ui.html](http://localhost:8091/swagger-ui.html)

### Postman Collection
A complete, pre-configured collection of REST API requests is available under:
📁 `postman/EShoppingZone.postman_collection.json`

---

## ❓ Troubleshooting & FAQ

<details>
<summary><b>1. Order placement fails with HTTP 402 (Insufficient Balance)?</b></summary>

* **Cause**: You selected **EShoppingZone E-Wallet** for payment, but your wallet balance is less than the checkout total.
* **Resolution**: Go to [http://localhost:8000/wallet](http://localhost:8000/wallet) to add money, or select **Cash on Delivery (COD)** on the payment screen.
</details>

<details>
<summary><b>2. MySQL Connection Refused or Database Not Found?</b></summary>

* Ensure MySQL server is running on port `3306`.
* The application configuration enables `createDatabaseIfNotExist=true`, which automatically creates the required `eshopping_*` schemas on first boot.
</details>

<details>
<summary><b>3. RabbitMQ Connection Error?</b></summary>

* Ensure RabbitMQ service is active on port `5672` (default credentials: `guest` / `guest`).
* You can access the RabbitMQ Management UI at [http://localhost:15672](http://localhost:15672).
</details>

---

## 👨‍💻 Project Information
* **Author**: Logeshkanna R P
* **Project Name**: EShoppingZone Microservices E-Commerce Platform
* **Architecture**: Event-Driven Spring Boot 3.3 Microservices with Eureka, Gateway, OpenFeign, and RabbitMQ
* **Repository**: [ESShoppingZone_Capgemini-TrainingProject-updated](https://github.com/Logeshkanna0406/ESShoppingZone_Capgemini-TrainingProject-updated.git)
