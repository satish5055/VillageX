# VillageX — Complete Rural Business Ecosystem Platform

VillageX is a modular Java 17 + Jakarta Servlet 6 + Hibernate 6 + MySQL 8+ web platform connecting village producers, farmers, women entrepreneurs, local service providers, delivery partners, and rural customers in one unified digital economy.

---

## 1. Technology Stack
- **Language & Build**: Java 17, Maven WAR (`VillageX`)
- **Web Layer**: Jakarta Servlet 6.0, JSP + JSTL 3.0, Bootstrap 5.3, Bootstrap Icons, Chart.js 4.4
- **ORM & Database**: Hibernate ORM 6.6.4, MySQL 8+ (`mysql-connector-j` 9.1.0), H2 (in-memory test scope)
- **Security**: `jBCrypt` 0.4 password hashing, `CsrfUtil` token protection, `AuthFilter` role-based access control, `SecurityHeadersFilter`, validated file uploads, SHA-256 reset tokens
- **Email Integration**: Jakarta Mail (`org.eclipse.angus:jakarta.mail`) via SMTP environment variables
- **Testing**: JUnit Jupiter 5.10.2

---

## 2. Project Structure
- `src/main/java/com/villagex/model/` — Hibernate JPA entities (`Village`, `User`, `Business`, `VendorApplication`, `ProductCategory`, `Product`, `ProductImage`, `Cart`, `CartItem`, `Address`, `CustomerOrder`, `OrderItem`, `Payment`, `DeliveryPartner`, `Delivery`, `Wishlist`, `Review`, `Service`, `ServiceBooking`, `Job`, `JobApplication`, `CommunityPost`, `Notification`)
- `src/main/java/com/villagex/dao/` — Hibernate DAOs using `HibernateUtil.inTransaction(...)`
- `src/main/java/com/villagex/service/` — Business logic & transactional services (`AuthService`, `VendorService`, `ProductService`, `MarketplaceService`, `OrderService`, `PaymentService`, `DeliveryService`, `EcosystemService`, `EmailService`)
- `src/main/java/com/villagex/filter/` — `AuthFilter`, `SecurityHeadersFilter`
- `src/main/java/com/villagex/controller/` — Servlets for auth, vendor portal, marketplace, cart/checkout/orders, payments, delivery, admin panel, and ecosystem hubs
- `src/main/java/com/villagex/util/` — `ConfigUtil`, `HibernateUtil`, `CsrfUtil`, `SecurityUtil`, `ValidationUtil`, `FileStorageUtil`, `AdminBootstrap`, `AppContextListener`
- `src/main/webapp/` — Public JSPs, `/WEB-INF/jspf/` reusable layout partials, and role-protected `/WEB-INF/views/{account,customer,vendor,admin,delivery,ecosystem,error}/`
- `database/schema.sql` & `database/migrations/` — Full MySQL schema & non-destructive upgrade script

---

## 3. Database Setup & Upgrade (Preserving Existing Data)

### Fresh Installation
Run `database/schema.sql` in MySQL 8+:
```sql
SOURCE database/schema.sql;
```

### Existing Database (`villagex_db`) Upgrade
If you already have records in `users`, `businesses`, `villages`, `products`, `customer_orders`, or `order_items`:
1. Run `database/migrations/V2__upgrade_existing_villagex_db.sql` first.
2. Then run `database/schema.sql` (all `CREATE TABLE IF NOT EXISTS` statements safely add new tables without modifying existing rows).

---

## 4. Environment & Credentials Configuration
Database passwords and API keys are **never hardcoded** in Java or `hibernate.cfg.xml`.

1. Copy `.env.example` to `.env` (or `~/.villagex/.env`):
   ```bash
   cp .env.example .env
   ```
2. Set your local MySQL credentials in `.env`:
   ```properties
   VILLAGEX_DB_URL=jdbc:mysql://localhost:3306/villagex_db?createDatabaseIfNotExist=true&sslMode=DISABLED&allowPublicKeyRetrieval=true&serverTimezone=UTC
   VILLAGEX_DB_USER=root
   VILLAGEX_DB_PASSWORD=your_mysql_password
   ```
   *(Alternatively, set OS environment variables or JVM `-D` properties in Tomcat.)*

---

## 5. Creating the Initial Admin Account
There are **no hardcoded default admin passwords**. Use either method:

### Option A: Environment Bootstrap on Startup
Add to `.env` before starting Tomcat (only runs if zero `ADMIN` users exist):
```properties
VILLAGEX_INIT_ADMIN_NAME=Platform Admin
VILLAGEX_INIT_ADMIN_EMAIL=admin@villagex.local
VILLAGEX_INIT_ADMIN_PASSWORD=ChooseAStrongPassword123
```

### Option B: CLI Bootstrap
```bash
mvn compile exec:java -Dexec.mainClass="com.villagex.util.AdminBootstrap" \
  -Dexec.args="PlatformAdmin admin@villagex.local ChooseAStrongPassword123"
```

---

## 6. External Integrations (Optional Credentials)
1. **SMTP Email (Forgot Password Links)**:
   Set `VILLAGEX_SMTP_HOST`, `VILLAGEX_SMTP_PORT`, `VILLAGEX_SMTP_USER`, `VILLAGEX_SMTP_PASSWORD`, and `VILLAGEX_MAIL_FROM`. When unconfigured, Forgot Password explicitly reports that SMTP credentials are required.
2. **Razorpay Online Payments (Test Mode)**:
   Set `VILLAGEX_RAZORPAY_KEY_ID` (`rzp_test_...`) and `VILLAGEX_RAZORPAY_KEY_SECRET`. VillageX verifies HMAC-SHA256 signatures and never stores card details or secrets in the database. When unconfigured, customers are informed and can switch to Cash on Delivery (COD).

---

## 7. Building, Running & Testing

### Compile & Run Automated Tests
```bash
mvn clean test
```
Tests run against isolated in-memory H2 databases (plus Hibernate mapping validation) so your local MySQL `villagex_db` records are never altered during test runs.

### Build WAR & Deploy to Tomcat 10.1
```bash
mvn clean package
```
Deploy `target/VillageX.war` (or IntelliJ `VillageX:war exploded`) on Apache Tomcat 10.1 and open:
`http://localhost:8080/VillageX/`

---

## 8. Implemented Features Summary
- **Authentication & Roles**: `CUSTOMER`, `VENDOR`, `ADMIN`, `DELIVERY_PARTNER`, BCrypt hashing, CSRF-protected login/logout/forms, profile management, change password, forgot/reset password, account suspension/activation.
- **Vendor Onboarding & Portal**: Extended vendor registration with village/address/document upload, admin approval/rejection with remarks, vendor resubmission, approved-only product publishing, multi-image upload, discount pricing, stock management, order fulfillment, and sales report.
- **Customer Marketplace & Cart**: Search, category/hub/village filters, price sorting, pagination, product details, related products, wishlist, reviews & ratings, delivery addresses, persistent cart, transactional multi-vendor checkout (`PESSIMISTIC_WRITE` stock lock), cancellation with stock restoration, return requests, and printable invoices.
- **Admin Console**: 8 live KPI cards, Chart.js overview, vendor approval queue, user suspension, product/category/village moderation, order management, payment refunds, delivery partner approval/assignment, reports, and activity stream.
- **Payments & Delivery**: COD + Razorpay Test Mode integration, refund tracking, delivery partner registration/approval, assignment, status progression, and customer delivery tracking.
- **Village Ecosystem Modules**: Agriculture Hub, Dairy & Livestock, Women Entrepreneurs, Local Services & Bookings, Jobs & Skill Training Applications, Community Announcements/Events, and Business Directory.

---

## 9. Remaining Limitations
- Email delivery and Razorpay online payments operate in live/test mode only after configuring SMTP and Razorpay test credentials in `.env`.
- Uploaded files default to `<java.io.tmpdir>/villagex-uploads` unless `VILLAGEX_UPLOAD_DIR` is set to a persistent directory.
- No live SMS OTP gateway is bundled; mobile numbers are validated structurally on the server.
