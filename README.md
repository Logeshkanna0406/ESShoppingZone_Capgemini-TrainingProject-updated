# 🛒 EShoppingZone – Distributed E-Commerce Microservices Platform
### *Capgemini Training Project*

[![Java](https://img.shields.io/badge/Java-17-orange.svg?style=for-the-badge&logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.x-brightgreen.svg?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.x-blue.svg?style=for-the-badge&logo=spring)](https://spring.io/projects/spring-cloud)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg?style=for-the-badge&logo=mysql)](https://www.mysql.com/)
[![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-orange.svg?style=for-the-badge&logo=rabbitmq)](https://www.rabbitmq.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?style=for-the-badge&logo=docker)](https://www.docker.com/)

---

## 📑 Table of Contents
1. [Project Overview](#-project-overview)
2. [Microservices Architecture](#-microservices-architecture)
3. [End-to-End System Workflows](#-end-to-end-system-workflows)
   - [Workflow 1: User Registration, Authentication & RBAC](#workflow-1-user-registration-authentication--rbac)
   - [Workflow 2: Product Catalog & Search](#workflow-2-product-catalog--search)
   - [Workflow 3: Shopping Cart & Price Verification](#workflow-3-shopping-cart--price-verification)
   - [Workflow 4: Checkout & Dual Wallet Settlement Engine](#workflow-4-checkout--dual-wallet-settlement-engine)
   - [Workflow 5: Order State Machine & Delivery Lifecycle](#workflow-5-order-state-machine--delivery-lifecycle)
   - [Workflow 6: Asynchronous Event-Driven Notifications](#workflow-6-asynchronous-event-driven-notifications)
4. [Services & Database Directory](#-services--database-directory)
5. [Pre-Seeded Demo Credentials](#-pre-seeded-demo-credentials)
6. [Step-by-Step Setup & Execution](#-step-by-step-setup--execution)
   - [Method 1: Spring Tool Suite (STS) / Eclipse / IntelliJ IDEA](#method-1-spring-tool-suite-sts--eclipse--intellij-idea)
   - [Method 2: PowerShell Scripts / Terminal](#method-2-powershell-scripts--terminal)
   - [Method 3: Docker Compose (One-Click)](#method-3-docker-compose-one-click)
7. [API Documentation & Postman](#-api-documentation--postman)
8. [Troubleshooting & Common Questions](#-troubleshooting--common-questions)

---

## 🌟 Project Overview

**EShoppingZone** is a production-grade, distributed e-commerce application modeled around an event-driven microservices architecture. It demonstrates industry best practices for distributed systems:

* **Microservice Isolation**: **7 distinct services** with dedicated single-responsibility databases.
* **Synchronous Inter-Service RPC**: Declarative HTTP client communication via **Spring Cloud OpenFeign**.
* **Asynchronous Event Streaming**: Decoupled domain events using **RabbitMQ Topic Exchanges**.
* **Dual Wallet Settlement**: Financial ledger handling customer payments, multi-merchant split payouts, and atomic refunds with zero balance anomalies.
* **Role-Based Access Control (RBAC)**: Fine-grained security for `CUSTOMER`, `MERCHANT`, `ADMIN`, and `DELIVERY_AGENT`.
* **Responsive UI**: Server-side rendered frontend using **Thymeleaf, HTML5, CSS3, and JavaScript**.

---

## 🏗 Microservices Architecture

```
                                 ┌─────────────────────────────────┐
                                 │     Browser / Client Devices    │
                                 └────────────────┬────────────────┘
                                                  │
                                                  ▼
                       ┌─────────────────────────────────────────────────────┐
                       │           website-controller (Port 8080)            │
                       │           [Thymeleaf UI + Feign Client Gateway]     │
                       └───────────┬─────────────────────────────┬───────────┘
                                   │                             │
                   ┌───────────────┼───────────────┐             │
           (Feign) │       (Feign) │       (Feign) │             │ (Feign)
                   ▼               ▼               ▼             ▼
          ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
          │   Profile   │ │   Product   │ │    Cart     │ │   Wallet    │
          │   Service   │ │   Service   │ │   Service   │ │   Service   │
          │ (Port 8081) │ │ (Port 8082) │ │ (Port 8083) │ │ (Port 8085) │
          └──────┬──────┘ └──────┬──────┘ └──────┬──────┘ └──────┬──────┘
                 │               │               │               │
                 │               ▲               │ (Feign)       │
                 │               └───────────────┤               │
                 │                               ▼               │
                 │                       ┌─────────────┐         │
                 │                       │    Order    │         │
                 │                       │   Service   │◄────────┘ (Feign Settlement)
                 │                       │ (Port 8084) │
                 │                       └──────┬──────┘
                 │                              │
                 │      (RabbitMQ Topic Exchange: eshopping.events)
                 │                              │
                 ▼                              ▼
          ┌─────────────────────────────────────────────────────────────┐
          │                 notification-service (Port 8086)            │
          │             [Listens to Events & Manages In-App Alerts]      │
          └─────────────────────────────────────────────────────────────┘
```

---

## 🔄 End-to-End System Workflows

### Workflow 1: User Registration, Authentication & RBAC

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Web as website-controller (8080)
    participant Profile as profile-service (8081)
    participant DB as eshopping_profile

    User->>Web: Submit Registration / Login Form
    Web->>Profile: POST /api/auth/login or /register (Feign)
    Profile->>DB: Check email / Verify BCrypt password hash
    DB-->>Profile: User Record & Roles
    Profile-->>Web: Return JWT Token & User Profile (Roles: CUSTOMER / MERCHANT / ADMIN / DELIVERY_AGENT)
    Web-->>User: Store Session / Set Authentication Cookie & Redirect to Dashboard
```

* **Customer**: Can browse, buy, top-up customer wallet, manage delivery addresses, and cancel pre-shipped orders.
* **Merchant**: Manages product catalog and withdraws accumulated merchant sale credits to bank accounts.
* **Admin**: Monitors all platform orders, assigns delivery agents, and manages user accounts.
* **Delivery Agent**: Views assigned orders and updates shipment states (`ORDERED` &rarr; `SHIPPED` &rarr; `DELIVERED`).

---

### Workflow 2: Product Catalog & Search

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Web as website-controller (8080)
    participant Product as product-service (8082)
    participant DB as eshopping_product

    Customer->>Web: Search "laptop" / Filter by Category
    Web->>Product: GET /api/products/search?keyword=laptop (Feign)
    Product->>DB: Query active products matching keywords/categories
    DB-->>Product: List of matching products
    Product-->>Web: Return ProductDTO list with stock & merchant ID
    Web-->>Customer: Render responsive catalog cards with real-time stock
```

---

### Workflow 3: Shopping Cart & Price Verification

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Cart as cart-service (8083)
    participant Product as product-service (8082)
    participant DB as eshopping_cart

    Customer->>Cart: POST /api/cart/items (Add Product ID: 5, Quantity: 2)
    Cart->>Product: GET /api/products/5 (Feign verification)
    Product-->>Cart: Product details (Authoritative Price: ₹45,000, In Stock: true)
    Cart->>DB: Save CartItem with authoritative price & recalculate total
    DB-->>Cart: Updated cart entity
    Cart-->>Customer: Return CartDTO (Subtotal: ₹90,000)
```

---

### Workflow 4: Checkout & Dual Wallet Settlement Engine

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Web as website-controller (8080)
    participant Order as order-service (8084)
    participant Wallet as wallet-service (8085)
    participant Rabbit as RabbitMQ (eshopping.events)

    Customer->>Web: Choose Payment (Wallet / COD) & Click "Place Order"
    Web->>Order: POST /api/orders (CreateOrderRequestDto)
    alt Payment Method: WALLET
        Order->>Wallet: POST /api/wallets/pay (Debit Customer, Credit Multi-Merchants)
        alt Sufficient Balance
            Wallet->>Wallet: Atomic Ledger Debit Customer ₹90,000
            Wallet->>Wallet: Credit Merchant A & Merchant B according to item distribution
            Wallet-->>Order: 200 OK (Payment Successful)
        else Insufficient Balance
            Wallet-->>Order: 402 Payment Required ("Insufficient balance")
            Order-->>Web: Throw Payment Exception & Display Error
        end
    end
    Order->>Rabbit: Publish "order.created" Event
    Order-->>Web: Return Created OrderDTO
    Web-->>Customer: Render Order Confirmation & Visual Tracking
```

---

### Workflow 5: Order State Machine & Delivery Lifecycle

```mermaid
stateDiagram-v2
    [*] --> ORDERED : Order Placed (COD / Wallet Paid)
    ORDERED --> SHIPPED : Delivery Agent picks up order
    ORDERED --> CANCELLED : Customer cancels order before shipping
    CANCELLED --> REFUNDED : Auto-credit refund to Customer Wallet
    SHIPPED --> DELIVERED : Delivery Agent completes doorstep handover
    DELIVERED --> [*]
    REFUNDED --> [*]
```

---

### Workflow 6: Asynchronous Event-Driven Notifications

```mermaid
sequenceDiagram
    autonumber
    participant Order as order-service (8084)
    participant Rabbit as RabbitMQ Topic Exchange (eshopping.events)
    participant Queue as eshopping.notifications.queue
    participant Notif as notification-service (8086)
    participant DB as eshopping_notification

    Order->>Rabbit: Publish Event (Routing Key: order.created / order.shipped / order.delivered)
    Rabbit->>Queue: Route message to bound queue
    Queue->>Notif: @RabbitListener consumes event message
    Notif->>DB: Save notification record (UserId, Title, Message, Status: UNREAD)
    Notif-->>Customer: Display real-time badge count & in-app alerts on frontend
```

---

## 🗄 Services & Database Directory

| Service | Port | MySQL Database | Primary Purpose | Key Endpoints |
| :--- | :---: | :--- | :--- | :--- |
| **`website-controller`** | `8080` | *(Edge Proxy)* | Web UI, Thymeleaf templates, Feign orchestration | `/`, `/login`, `/products`, `/cart`, `/checkout`, `/orders` |
| **`profile-service`** | `8081` | `eshopping_profile` | User profiles, BCrypt auth, address book, JWT tokens | `/api/auth/**`, `/api/profiles/**`, `/api/addresses/**` |
| **`product-service`** | `8082` | `eshopping_product` | Product catalog, categories, inventory stock | `/api/products/**`, `/api/categories/**` |
| **`cart-service`** | `8083` | `eshopping_cart` | Shopping carts, item management, pricing sync | `/api/cart/**` |
| **`order-service`** | `8084` | `eshopping_order` | Order creation, tracking, status transitions, cancellations | `/api/orders/**` |
| **`wallet-service`** | `8085` | `eshopping_wallet` | Dual wallets, top-up, multi-merchant settlement, refunds | `/api/wallets/**` |
| **`notification-service`** | `8086` | `eshopping_notification` | RabbitMQ event consumer, user in-app notifications | `/api/notifications/**` |

---

## 🔑 Pre-Seeded Demo Credentials

All test accounts come pre-loaded in the database with the default password: **`Password@123`**

| Role | Email | Password | Pre-seeded Details |
| :--- | :--- | :--- | :--- |
| 🧑 **Customer 1** | `customer1@example.com` | `Password@123` | Rahul Sharma (Has pre-seeded addresses & initial wallet balance) |
| 👩 **Customer 2** | `customer2@example.com` | `Password@123` | Priya Patel |
| 🏪 **Merchant** | `merchant@example.com` | `Password@123` | Apex Retailers Pvt Ltd (Seller ID: 3) |
| 👑 **Administrator** | `admin@example.com` | `Password@123` | Super Admin (Full system control & agent assignment) |
| 🚚 **Delivery Agent** | `delivery@example.com` | `Password@123` | Vikram Singh (Delivery Agent ID: 5) |

---

## 🚀 Step-by-Step Setup & Execution

### Prerequisites
* **Java 17 or higher**
* **Maven 3.9+**
* **MySQL 8.0+** (Running locally on port `3306`)
* **RabbitMQ 3.13+** (Running locally on port `5672`)
* *(Optional)* **Docker & Docker Desktop**

---

### Method 1: Spring Tool Suite (STS) / Eclipse / IntelliJ IDEA

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Logeshkanna0406/ESShoppingZone_Capgemini-TrainingProject.git
   cd ESShoppingZone_Capgemini-TrainingProject
   ```

2. **Import into STS / Eclipse:**
   * Go to **File** &rarr; **Import** &rarr; **Maven** &rarr; **Existing Maven Projects**.
   * Browse and select the root directory `ESShoppingZone_Capgemini-TrainingProject`.
   * Check all 7 submodules and click **Finish**.

3. **Verify Database Configuration:**
   * Each service is configured to automatically create its database on start (`createDatabaseIfNotExist=true`).
   * Default credentials are set in `application.yml` files (`root` / `Logesh@2005`).

4. **Launch the Microservices in this sequence:**
   1. `ProfileServiceApplication` (Port 8081)
   2. `ProductServiceApplication` (Port 8082)
   3. `CartServiceApplication` (Port 8083)
   4. `WalletServiceApplication` (Port 8085)
   5. `OrderServiceApplication` (Port 8084)
   6. `NotificationServiceApplication` (Port 8086)
   7. `WebsiteControllerApplication` (Port 8080)

5. **Access Application:**
   * Open your web browser at: **[http://localhost:8080](http://localhost:8080)**

---

### Method 2: PowerShell Scripts / Terminal

1. **Build all microservices:**
   ```powershell
   mvn clean install -DskipTests
   ```

2. **Start all 7 services simultaneously:**
   ```powershell
   .\start-services.ps1
   ```

3. **Stop all services:**
   ```powershell
   .\stop-services.ps1
   ```

---

### Method 3: Docker Compose (One-Click)

Run the entire platform including MySQL, RabbitMQ, and all 7 services in isolated containers:
```bash
docker compose up --build
```
To stop:
```bash
docker compose down
```

---

## 📖 API Documentation & Postman

### Interactive Swagger UI (OpenAPI 3.0)
* **Profile Service**: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
* **Product Service**: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)
* **Cart Service**: [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html)
* **Order Service**: [http://localhost:8084/swagger-ui.html](http://localhost:8084/swagger-ui.html)
* **Wallet Service**: [http://localhost:8085/swagger-ui.html](http://localhost:8085/swagger-ui.html)
* **Notification Service**: [http://localhost:8086/swagger-ui.html](http://localhost:8086/swagger-ui.html)

### Postman Collection
Import the pre-configured Postman collection located at:
`postman/EShoppingZone.postman_collection.json`

---

## ❓ Troubleshooting & Common Questions

<details>
<summary><b>1. Order placement failed with HTTP 402 (Insufficient Balance)</b></summary>

* **Reason**: You chose **EShoppingZone E-Wallet** for checkout, but the cart total exceeded the wallet balance.
* **Solution**: Either top up your wallet via [http://localhost:8080/wallet/add-money](http://localhost:8080/wallet/add-money) or select **Cash on Delivery (COD)** on the checkout screen.
</details>

<details>
<summary><b>2. MySQL Connection Refused / Unknown Database</b></summary>

* Ensure MySQL server is running on port `3306`.
* The services include `createDatabaseIfNotExist=true` in their JDBC URLs, so databases are created automatically upon initial launch.
</details>

<details>
<summary><b>3. RabbitMQ Connection Error</b></summary>

* Ensure RabbitMQ is running on port `5672` (Management UI on port `15672`).
* Default credentials configured: `guest` / `guest`.
</details>

---

## 👨‍💻 Author & Acknowledgements
* **Developer**: Logesh Kanna
* **Project**: Capgemini Training Project – EShoppingZone Microservices
* **Tech Stack**: Spring Boot, Spring Cloud OpenFeign, MySQL, RabbitMQ, Thymeleaf, Docker
