# ⚡ CyberMonday — Full-Stack Java E-Commerce Platform

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20Servlets-6.1-blue?logo=eclipseide&logoColor=white)
![Tomcat](https://img.shields.io/badge/Apache%20Tomcat-11-F8DC75?logo=apachetomcat&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-WAR-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5.10.2-25A162?logo=junit5&logoColor=white)

> **Team BroCode** | **GUVI HCL Hackathon — Review 2 Submission**  
> A modern, responsive, database-driven e-commerce web application built with **Java 17, Jakarta Servlets 6.1, JSP, JDBC, MySQL, and Maven**.

---

## Table of Contents

- [1. Project Overview & Problem Statement](#1-project-overview--problem-statement)
- [2. Key Features](#2-key-features)
- [3. Technology Stack](#3-technology-stack)
- [4. System Architecture](#4-system-architecture)
- [5. Project Folder Structure](#5-project-folder-structure)
- [6. Database Design & ER Diagram](#6-database-design--er-diagram)
- [7. Application Workflow](#7-application-workflow)
- [8. Security Architecture & User Roles](#8-security-architecture--user-roles)
- [9. Screenshots](#9-screenshots)
- [10. Installation & Local Setup](#10-installation--local-setup)
- [11. Testing & Actual Verification Results](#11-testing--actual-verification-results)
- [12. Known Limitations](#12-known-limitations)
- [13. Teamwork & Contributions](#13-teamwork--contributions)
- [14. Future Improvements](#14-future-improvements)

---

## 1. Project Overview & Problem Statement

Flash-sale events like **Cyber Monday** generate high user expectations around clear discount transparency, fast product discovery, real-time stock accuracy, and frictionless checkout. Many academic or prototype storefronts rely on hardcoded HTML lists, lack transactional stock safety, or expose weak password/session handling.

**CyberMonday** solves this using a layered **MVC + Service + DAO** architecture on **Jakarta EE 10 (Servlets 6.1 / Tomcat 11)** and **MySQL**:
- Real-time product catalog, relational categories, and dynamic discount calculations (`BigDecimal`).
- Seamless shopping cart (guest session cart automatically merged into MySQL `cart`/`cart_items` on login).
- Atomic JDBC transaction checkout (`orders` + `order_items` + stock deduction) preventing overselling.
- **Innovation Feature:** A role-protected **Admin Analytics Dashboard** (`/admin/analytics`) surfacing revenue KPIs, category performance bars, top-selling products, and low-stock inventory alerts.

---

## 2. Key Features

| Module | Capabilities |
| :--- | :--- |
| **Storefront (`/products`)** | Responsive 4-column product grid, live search, dynamic MySQL category filters, multi-mode sorting (featured, discount, price ascending/descending, A–Z), INR currency formatting, quick-view modal, **Flash Sale countdown timer**, **Top Picks**, and **Recently Viewed** strip. |
| **Product Details (`/product`)** | Dedicated product detail view with discount/savings breakdown, stock status indicator, quantity picker, Add-to-Cart action, and **Smart Related Product Recommendations**. |
| **Shopping Cart (`/cart`)** | Supports both guest sessions and persistent DB-backed carts (`cart` / `cart_items`), stock-capped quantity updates, item removal, and exact `BigDecimal` savings totals. |
| **Checkout (`/checkout`)** | Protected customer checkout with address/PIN validation and atomic JDBC transaction (`setAutoCommit(false)`) that deducts stock conditionally (`stock >= qty`), creates `orders` & `order_items`, and clears the cart. |
| **Authentication & Account (`/login`, `/register`, `/dashboard`)** | PBKDF2WithHmacSHA256 password hashing, session fixation protection (`changeSessionId()`), CSRF tokens, profile name updates, password changes, and itemized order history. |
| **Admin Analytics (`/admin/analytics`)** | Restricted to `ADMIN` role via `AuthFilter`; computes live revenue, order counts, units sold, average order value, average discount, category revenue bars, top-selling products, and low-stock alerts (`<= 5` units). |

---

## 3. Technology Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **Web / MVC** | Jakarta Servlet API 6.1.0, JSP, Filter API (`AuthFilter`, `SecurityHeadersFilter`) |
| **Database & Connectivity** | MySQL 8.0, JDBC (`mysql-connector-j` 8.4.0) |
| **Frontend** | HTML5, CSS3 (Custom Design System), Vanilla JavaScript (ES6+) |
| **Build & Packaging** | Apache Maven (`war` packaging, `maven-war-plugin` 3.4.0, `maven-surefire-plugin` 3.6.1) |
| **Testing** | JUnit Jupiter 5.10.2 |
| **Application Server** | Apache Tomcat 11 |

---

## 4. System Architecture

CyberMonday follows a strict 4-tier layered architecture separating HTTP routing, security filters, business validation, JDBC persistence, and presentation views:

```mermaid
flowchart TD
    Client["Browser (Desktop / Tablet / Mobile)"] --> Filters["Security Filters<br/>(SecurityHeadersFilter, AuthFilter)"]
    Filters --> Controllers["Jakarta Servlet Controllers<br/>(ProductServlet, ProductDetailServlet, CartServlet,<br/>CheckoutServlet, LoginServlet, RegisterServlet,<br/>DashboardServlet, AdminAnalyticsServlet)"]
    Controllers --> Views["JSP Views & Partials<br/>(products.jsp, WEB-INF/views/*.jsp)"]
    Controllers --> Services["Service Layer<br/>(CatalogService, AuthService, CartService,<br/>OrderService, AnalyticsService)"]
    Services --> Utils["Utilities<br/>(PasswordUtil, PriceUtil, CsrfUtil,<br/>ValidationUtil, HtmlUtil, ProductVisualUtil)"]
    Services --> DAOs["DAO Layer (JDBC PreparedStatements)<br/>(ProductDAO, CategoryDAO, UserDAO,<br/>CartDAO, OrderDAO, AnalyticsDAO)"]
    DAOs --> DBConn["DBConnection<br/>(Env Vars: CYBERMONDAY_DB_*)"]
    DBConn --> MySQL[("MySQL 8.0<br/>cyber_monday")]
```

---

## 5. Project Folder Structure

```text
CyberMonday/
├── pom.xml                                                # Maven build, WAR packaging, Surefire & JUnit 5
├── README.md                                              # Project documentation
├── docs/
│   └── screenshots/
│       └── README.md                                      # Screenshot inventory & capture status
└── src/
    ├── main/
    │   ├── java/com/cybermonday/
    │   │   ├── controller/
    │   │   │   ├── AdminAnalyticsServlet.java             # /admin/analytics KPI & chart controller
    │   │   │   ├── BaseServlet.java                       # Shared session, CSRF & safe-redirect logic
    │   │   │   ├── CartServlet.java                       # /cart add, update, remove actions
    │   │   │   ├── CheckoutServlet.java                   # /checkout & order confirmation PRG flow
    │   │   │   ├── DashboardServlet.java                  # /dashboard order history & profile updates
    │   │   │   ├── LoginServlet.java                      # /login authentication & cart merge
    │   │   │   ├── LogoutServlet.java                     # /logout session invalidation
    │   │   │   ├── ProductDetailServlet.java              # /product details & recently viewed tracking
    │   │   │   ├── ProductServlet.java                    # /products storefront catalog & sorting
    │   │   │   └── RegisterServlet.java                   # /register account creation
    │   │   ├── dao/
    │   │   │   ├── AnalyticsDAO.java                      # Aggregation SQL for Admin Analytics
    │   │   │   ├── CartDAO.java                           # Persistent MySQL cart & cart_items
    │   │   │   ├── CategoryDAO.java                       # Category lookup queries
    │   │   │   ├── DAOException.java                      # Diagnostic SQL wrapper exception
    │   │   │   ├── DBConnection.java                      # Environment-configured JDBC connection
    │   │   │   ├── OrderDAO.java                          # Transactional checkout & order history
    │   │   │   ├── ProductDAO.java                        # Product queries, category joins & related items
    │   │   │   └── UserDAO.java                           # User lookup, creation & credential updates
    │   │   ├── filter/
    │   │   │   ├── AuthFilter.java                        # Protects /checkout, /dashboard, /admin/*
    │   │   │   └── SecurityHeadersFilter.java             # Security headers, UTF-8 & CSRF init
    │   │   ├── model/
    │   │   │   ├── AnalyticsSummary.java
    │   │   │   ├── Cart.java
    │   │   │   ├── CartItem.java
    │   │   │   ├── Category.java
    │   │   │   ├── Order.java
    │   │   │   ├── OrderItem.java
    │   │   │   ├── Product.java
    │   │   │   └── User.java
    │   │   ├── service/
    │   │   │   ├── AnalyticsService.java
    │   │   │   ├── AuthService.java
    │   │   │   ├── CartService.java
    │   │   │   ├── CatalogService.java
    │   │   │   ├── OrderService.java
    │   │   │   └── ValidationException.java
    │   │   └── util/
    │   │       ├── CsrfUtil.java
    │   │       ├── HtmlUtil.java
    │   │       ├── PasswordUtil.java
    │   │       ├── PriceUtil.java
    │   │       ├── ProductVisualUtil.java
    │   │       └── ValidationUtil.java
    │   ├── resources/
    │   │   └── database/
    │   │       └── schema.sql                             # Non-destructive DDL & sample catalog seed
    │   └── webapp/
    │       ├── assets/css/cybermonday.css                 # Unified responsive design system
    │       ├── index.html                                 # Fallback redirect to /products
    │       ├── index.jsp                                  # Root redirect to /products
    │       ├── products.jsp                               # Main storefront catalog view
    │       └── WEB-INF/
    │           ├── web.xml                                # HttpOnly session cookies & welcome files
    │           └── views/
    │               ├── access-denied.jsp
    │               ├── admin-dashboard.jsp
    │               ├── cart.jsp
    │               ├── checkout.jsp
    │               ├── dashboard.jsp
    │               ├── error.jsp
    │               ├── login.jsp
    │               ├── order-confirmation.jsp
    │               ├── product-detail.jsp
    │               ├── register.jsp
    │               └── partials/
    │                   ├── footer.jspf
    │                   └── navbar.jspf
    └── test/
        └── java/com/cybermonday/
            ├── dao/ProductDAOTest.java                    # DB error-propagation unit tests
            ├── integration/DatabaseIntegrationTest.java   # Live MySQL integration tests (@Tag)
            ├── service/AuthServiceTest.java
            ├── service/CartAndOrderServiceTest.java
            ├── service/CatalogServiceTest.java
            ├── util/PasswordUtilTest.java
            └── util/PriceUtilAndValidationTest.java
```

---

## 6. Database Design & ER Diagram

The database `cyber_monday` uses 7 normalized tables (`CREATE TABLE IF NOT EXISTS` in [schema.sql](src/main/resources/database/schema.sql)):

```mermaid
erDiagram
    categories ||--o{ products : "categorizes"
    users ||--o| cart : "owns"
    cart ||--o{ cart_items : "contains"
    products ||--o{ cart_items : "referenced in"
    users ||--o{ orders : "places"
    orders ||--o{ order_items : "includes"
    products ||--o{ order_items : "ordered as"

    categories {
        int id PK
        varchar name UK
    }

    products {
        int id PK
        varchar name
        text description
        decimal price
        decimal discount
        int stock
        int category_id FK
        varchar image
    }

    users {
        int id PK
        varchar name
        varchar email UK
        varchar password
        varchar role
    }

    cart {
        int id PK
        int user_id FK
        timestamp created_at
    }

    cart_items {
        int id PK
        int cart_id FK
        int product_id FK
        int quantity
    }

    orders {
        int id PK
        int user_id FK
        decimal total_amount
        varchar status
        timestamp created_at
    }

    order_items {
        int id PK
        int order_id FK
        int product_id FK
        int quantity
        decimal unit_price
    }
```

### Tables & Relationships Summary
- `categories` ↔ `products`: One-to-many via `products.category_id` (`ON DELETE SET NULL`).
- `users` ↔ `cart`: One-to-one active persistent cart (`cart.user_id` unique, `ON DELETE CASCADE`).
- `cart` ↔ `cart_items` ↔ `products`: Many-to-many cart contents (`ON DELETE CASCADE`).
- `users` ↔ `orders`: One-to-many customer order history (`ON DELETE CASCADE`).
- `orders` ↔ `order_items` ↔ `products`: Many-to-many order line items capturing `unit_price` at time of purchase (`ON DELETE RESTRICT` on `product_id` to preserve historical order integrity).

---

## 7. Application Workflow

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant AuthFilter
    participant Servlet
    participant Service
    participant DAO
    participant MySQL

    User->>Browser: Browse /products
    Browser->>Servlet: GET /products
    Servlet->>Service: CatalogService.getAllProducts()
    Service->>DAO: ProductDAO + CategoryDAO
    DAO->>MySQL: PreparedStatement (LEFT JOIN categories)
    MySQL-->>Browser: Render Storefront (products.jsp)

    User->>Browser: Add item to Cart
    Browser->>Servlet: POST /cart (with CSRF token)
    Servlet->>Service: CartService.addToCart()
    Service-->>Browser: Updated Session / DB Cart

    User->>Browser: Proceed to /checkout
    Browser->>AuthFilter: GET /checkout
    AuthFilter->>Servlet: Authenticated Customer Allowed
    User->>Servlet: POST /checkout (Address + CSRF token)
    Servlet->>Service: OrderService.checkout()
    Service->>DAO: OrderDAO.placeOrder() [Transaction]
    DAO->>MySQL: Deduct Stock -> Insert Order -> Insert Items -> Clear Cart -> COMMIT
    MySQL-->>Browser: Redirect to Order Confirmation (#CM-ID)
```

---

## 8. Security Architecture & User Roles

| Security Control | Implementation |
| :--- | :--- |
| **Password Hashing** | `PasswordUtil` uses **PBKDF2WithHmacSHA256** (`65,536` iterations, 16-byte `SecureRandom` per-user salt, constant-time `MessageDigest.isEqual` verification). |
| **CSRF Protection** | `CsrfUtil` generates a 256-bit per-session synchronizer token verified on every state-changing `POST` request (`BaseServlet.verifyCsrf`). |
| **Session Fixation & Cookies** | `LoginServlet` and `RegisterServlet` invoke `request.changeSessionId()` upon authentication; `web.xml` enforces `<http-only>true</http-only>` and `COOKIE` tracking mode. |
| **Role-Based Authorization** | `AuthFilter` protects `/checkout`, `/dashboard`, and `/admin/*`. Unauthenticated users are redirected to `/login`; non-`ADMIN` users accessing `/admin/analytics` receive HTTP `403` (`access-denied.jsp`). |
| **SQL Injection Prevention** | All database queries use `PreparedStatement` with bound parameters (`?`) and try-with-resources cleanup. |
| **XSS & Header Hardening** | `HtmlUtil.escapeHtml` encodes all rendered user/database fields; `SecurityHeadersFilter` adds `X-Content-Type-Options: nosniff`, `X-Frame-Options: SAMEORIGIN`, and `Referrer-Policy`. |
| **Credential Safety** | Zero passwords or secrets exist in Java, SQL, or Markdown files; credentials are injected purely via environment variables. |

### User Roles
- **`CUSTOMER`** (default on `/register`): Browse catalog, manage persistent cart, place orders, view order history, update profile & password.
- **`ADMIN`**: All customer permissions plus access to `/admin/analytics` (**Admin Analytics Dashboard**). To promote an existing registered account to `ADMIN` locally:
  ```sql
  UPDATE users SET role = 'ADMIN' WHERE email = 'your-admin-email@example.com';
  ```

---

## 9. Screenshots

> **Status: Pending Capture** — Live application screenshots have not been captured yet because Apache Tomcat 11 and MySQL database credentials (`CYBERMONDAY_DB_USER` / `CYBERMONDAY_DB_PASSWORD`) are not active in the current verification environment.
>
> See [`docs/screenshots/README.md`](docs/screenshots/README.md) for the screenshot checklist (`storefront.png`, `product-detail.png`, `cart-checkout.png`, `user-dashboard.png`, `admin-analytics.png`) and capture steps.

---

## 10. Installation & Local Setup

### Prerequisites
- **Java Development Kit (JDK)** 17 or higher
- **Apache Maven** 3.8+
- **MySQL Server** 8.0+
- **Apache Tomcat** 11.x (Jakarta Servlet 6.1 compatible)

### Step 1: Initialize MySQL Database (Non-Destructive)
Run [src/main/resources/database/schema.sql](src/main/resources/database/schema.sql) in MySQL Workbench or the MySQL CLI. All statements use `CREATE TABLE IF NOT EXISTS` and `INSERT IGNORE` so existing data is preserved:
```sql
SOURCE src/main/resources/database/schema.sql;
```

### Step 2: Configure Environment Variables
Set the following environment variables in your OS or IntelliJ Tomcat Run Configuration (never commit credentials to Git):

```powershell
# PowerShell (Current User)
[System.Environment]::SetEnvironmentVariable("CYBERMONDAY_DB_USER", "<your_mysql_user>", "User")
[System.Environment]::SetEnvironmentVariable("CYBERMONDAY_DB_PASSWORD", "<your_mysql_password>", "User")
# Optional override (defaults to jdbc:mysql://localhost:3306/cyber_monday?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC)
[System.Environment]::SetEnvironmentVariable("CYBERMONDAY_DB_URL", "jdbc:mysql://localhost:3306/cyber_monday?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", "User")
```

### Step 3: Build & Package with Maven
```bash
mvn clean test
mvn clean package
```
This produces `target/CyberMonday.war`.

### Step 4: Deploy to Apache Tomcat 11
1. Copy `target/CyberMonday.war` into `<TOMCAT_HOME>/webapps/` (or run the `CyberMonday:war exploded` artifact from IntelliJ IDEA).
2. Ensure `CYBERMONDAY_DB_USER` and `CYBERMONDAY_DB_PASSWORD` are set in Tomcat's environment.
3. Start Tomcat 11 and open:
   - `http://localhost:8080/CyberMonday/` (auto-redirects to `/products`)

---

## 11. Testing & Actual Verification Results

Tests are separated into **Unit Tests** (fast, in-memory DAO stubs with zero external DB dependency) and **Integration Tests** (`@Tag("integration")` in `DatabaseIntegrationTest.java`, guarded by JUnit `Assumptions.assumeTrue(DBConnection.checkConnection())`).

### Running Tests
```bash
# Run full suite (unit tests always run; integration test runs when MySQL env vars are configured)
mvn clean test

# Run unit tests only
mvn test -Dgroups="!integration"
```

### Observed Test Execution Results (`mvn -o clean test`)
- **Total Tests Executed:** `19`
- **Passed (Unit Tests):** `18` (`ProductDAOTest`, `AuthServiceTest`, `CartAndOrderServiceTest`, `CatalogServiceTest`, `PasswordUtilTest`, `PriceUtilAndValidationTest`)
- **Failures / Errors:** `0`
- **Skipped:** `1` (`DatabaseIntegrationTest` — skipped cleanly via JUnit `Assumptions` because `CYBERMONDAY_DB_USER` / `CYBERMONDAY_DB_PASSWORD` were not set in the local test shell)
- **Maven WAR Build (`mvn clean package`):** `BUILD SUCCESS` (`target/CyberMonday.war`)

---

## 12. Known Limitations

1. **Live MySQL Integration & Tomcat HTTP Verification:** MySQL Server 8.0 is installed locally on port `3306`, but `CYBERMONDAY_DB_USER` / `CYBERMONDAY_DB_PASSWORD` are not configured in the execution environment, and Tomcat 11 was not running during automated checks. Live end-to-end HTTP walkthroughs and live screenshots are therefore pending local credential configuration and server startup.
2. **Product Visuals:** Product cards render crisp category-matched emoji/gradient visuals instead of raster `.png` files so there are zero broken image links until product image assets are added under `src/main/webapp/assets/images/`.
3. **In-Memory / Session Rate Limiting:** Login attempts are validated cleanly, though brute-force rate limiting is deferred to future work.

---

## 13. Teamwork & Contributions

### Verified Git Contributors
Based on `git log --all`:
- **Hardik Singal** (`hardik4bd8@gamil.com` / `hardik4bd8@gmail.com`) — Repository initialization, Review 1 implementation, storefront design, Maven & Tomcat setup, and Review 2 full-stack expansion.

### Modular Ownership Structure (Team BroCode)
The codebase is cleanly partitioned by layer so team members can work independently on feature branches without merge conflicts:
- **Catalog & Storefront UI:** `ProductServlet`, `ProductDetailServlet`, `CatalogService`, `ProductDAO`, `CategoryDAO`, `products.jsp`, `product-detail.jsp`, `cybermonday.css`
- **Authentication & Security:** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `DashboardServlet`, `AuthService`, `UserDAO`, `AuthFilter`, `SecurityHeadersFilter`, `PasswordUtil`, `CsrfUtil`
- **Cart & Order Transactions:** `CartServlet`, `CheckoutServlet`, `CartService`, `OrderService`, `CartDAO`, `OrderDAO`, `cart.jsp`, `checkout.jsp`, `order-confirmation.jsp`
- **Innovation (Admin Analytics):** `AdminAnalyticsServlet`, `AnalyticsService`, `AnalyticsDAO`, `AnalyticsSummary`, `admin-dashboard.jsp`

### Contribution Guide
1. Create a descriptive branch from `main` (e.g., `feature/admin-crud` or `fix/cart-validation`).
2. Keep business logic in `com.cybermonday.service`, SQL strictly inside `com.cybermonday.dao` using `PreparedStatement` + try-with-resources, and output encoding via `HtmlUtil.escapeHtml`.
3. Add JUnit 5 unit tests under `src/test/java/` and verify `mvn clean test` passes before opening a Pull Request.

---

## 14. Future Improvements

- Admin Product CRUD management UI (create/edit/restock products directly from `/admin/analytics`).
- Product raster image upload & local static asset serving.
- Paginated catalog queries for large product inventories.
- Email order receipts and exportable CSV/PDF analytics reports.
