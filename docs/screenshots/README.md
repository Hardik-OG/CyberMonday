# Application Screenshots (Pending Capture)

Live screenshots of the running **CyberMonday** web application are pending capture once Apache Tomcat 11 is started locally with `CYBERMONDAY_DB_USER` and `CYBERMONDAY_DB_PASSWORD` configured for MySQL.

## Planned Screenshot Inventory

| File | Route | Description | Status |
| :--- | :--- | :--- | :---: |
| `storefront.png` | `/products` | Hero section, live countdown timer, featured picks, category pills, search & sort | Pending Capture |
| `product-detail.png` | `/product?id=1` | Product details view, pricing/savings breakdown, Add to Cart & related items | Pending Capture |
| `cart-checkout.png` | `/cart` & `/checkout` | Shopping cart line items, BigDecimal savings calculation, and secure checkout | Pending Capture |
| `user-dashboard.png` | `/dashboard` | Customer order history and profile/password management | Pending Capture |
| `admin-analytics.png` | `/admin/analytics` | Admin Analytics Dashboard (KPIs, Category bar chart, Top sellers, Low-stock alerts) | Pending Capture |

## How to Capture Screenshots Locally
1. Configure `CYBERMONDAY_DB_USER` and `CYBERMONDAY_DB_PASSWORD` for MySQL (`cyber_monday`).
2. Build `target/CyberMonday.war` using `mvn clean package`.
3. Start **Apache Tomcat 11** and open `http://localhost:8080/CyberMonday/`.
4. Save screenshots into this `docs/screenshots/` directory using the filenames above.
