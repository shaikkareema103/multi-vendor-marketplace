# Multi-Vendor E-Commerce Marketplace

A full stack multi-vendor e-commerce platform where multiple sellers can
register, list products and manage orders through a vendor dashboard.
Buyers can browse, search, add to cart and purchase from multiple vendors
in a single checkout. An Admin panel controls platform-wide settings,
vendor approvals and analytics.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3, Spring Security, Spring Data JPA |
| Frontend | HTML5, CSS3, Vanilla JavaScript (ES6+) |
| Database | MySQL 8 |
| Authentication | JWT (JSON Web Tokens) |
| Build Tool | Maven |
| Server | Spring Boot Embedded Tomcat |

---

## Prerequisites

Before running this project make sure you have installed:

- Java 21 or higher
- Maven 3.9+
- MySQL 8.0+
- Any modern browser (Chrome, Firefox, Edge)

---

## How to Run

### Step 1 — Clone or download the project

If you have the zip file extract it to a folder like:
```
C:\projects\marketplace
```

### Step 2 — Create the MySQL database

Open MySQL Workbench or MySQL command line and run:
```sql
CREATE DATABASE marketplace;
```

### Step 3 — Configure database connection

Open this file:
```
src/main/resources/application.properties
```

Update your MySQL password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/marketplace?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080

jwt.secret=marketplacesecretkey1234567890abcdefghijklmnopqrstuvwxyz
jwt.expiration=86400000
```

### Step 4 — Run the project

Open a terminal in the project root folder and run:
```bash
mvn spring-boot:run
```

Wait for this message:
```
Started MarketplaceApplication in x.xxx seconds
```

### Step 5 — Open the application

Open your browser and go to:
```
http://localhost:8080/login.html
```

---

## Test Accounts

| Role | Email | Password |
|------|-------|----------|
| Buyer | buyer2@test.com | password123 |
| Vendor | vendor@test.com | password123 |
| Admin | admin@test.com | password123 |

---

## Project Structure

```
marketplace/
├── src/
│   ├── main/
│   │   ├── java/com/marketplace/marketplace/
│   │   │   ├── config/          — Security, CORS config
│   │   │   ├── controller/      — REST API controllers
│   │   │   ├── dto/             — Request and Response DTOs
│   │   │   ├── exception/       — Global exception handler
│   │   │   ├── model/           — JPA entity classes
│   │   │   ├── repository/      — Spring Data JPA repositories
│   │   │   ├── security/        — JWT filter and utilities
│   │   │   └── service/         — Business logic layer
│   │   └── resources/
│   │       ├── static/          — Frontend HTML, CSS, JS files
│   │       └── application.properties
└── pom.xml
```

---

## Features

### Buyer Features
- Browse 24 products across 8 categories
- Search and filter products by category and price
- Add products to cart from multiple vendors
- Place orders with shipping address
- View order history and status

### Vendor Features
- Apply to become a vendor
- Manage product listings (add, edit, delete)
- View incoming orders
- Dashboard with revenue charts and analytics
- Low stock alerts

### Admin Features
- Approve or reject vendor applications
- View all users and vendors
- Platform-wide analytics dashboard
- Revenue trends and top products
- Recent orders overview

---

## API Endpoints Summary

### Authentication
```
POST /api/auth/register    — Register new user
POST /api/auth/login       — Login and get JWT token
```

### Products
```
GET  /api/products         — Browse all products
GET  /api/products/{id}    — Get product details
GET  /api/products/search  — Search products
GET  /api/categories       — Get all categories
```

### Cart
```
GET    /api/cart              — View cart
POST   /api/cart/items        — Add item to cart
PUT    /api/cart/items/{id}   — Update quantity
DELETE /api/cart/items/{id}   — Remove item
```

### Orders
```
POST /api/orders         — Place order
GET  /api/orders         — View order history
GET  /api/orders/{id}    — View order details
```

### Vendor Dashboard
```
GET /api/vendor/dashboard/summary       — Summary stats
GET /api/vendor/dashboard/revenue       — Monthly revenue
GET /api/vendor/dashboard/top-products  — Top products
GET /api/vendor/dashboard/low-stock     — Low stock alerts
GET /api/vendor/dashboard/recent-orders — Recent orders
```

### Admin Dashboard
```
GET /api/admin/dashboard/summary      — Platform summary
GET /api/admin/dashboard/revenue      — Revenue trends
GET /api/admin/dashboard/top-vendors  — Top vendors
GET /api/admin/dashboard/top-products — Top products
GET /api/admin/orders                 — All orders
GET /api/admin/users                  — All users
GET /api/admin/vendors                — All vendors
PUT /api/admin/vendors/{id}/status    — Approve or reject vendor
```

---

## Database Schema

| Table | Description |
|-------|-------------|
| users | All users with roles (BUYER, VENDOR, ADMIN) |
| vendor_profiles | Vendor shop details and approval status |
| categories | Product categories (8 categories) |
| products | Product listings with images |
| product_images | Product image URLs |
| carts | Buyer shopping carts |
| cart_items | Items in each cart |
| orders | Placed orders |
| order_items | Individual items in each order |
| reviews | Product reviews by buyers |
| refresh_tokens | JWT refresh tokens |

---

## Sample Data

The application comes pre-loaded with:

- **8 Categories** — Electronics, Fashion, Home & Kitchen, Books, Sports, Beauty, Groceries, Toys
- **8 Vendors** — Tech Store, FashionHub, HomeComfort, BookWorld, SportsPro, BeautyGlow, FreshMart, ToyLand
- **24 Products** — 3 products per category with real images

---

## Future Enhancements

The following features can be added to extend the platform:

| Feature | Description |
|---------|-------------|
| Payment Gateway | Integrate Razorpay or Stripe for real payments |
| Email Notifications | Send order confirmation and status update emails |
| Product Reviews | Allow buyers to rate and review after delivery |
| Wishlist | Save products to wishlist for later purchase |
| Coupon Codes | Apply discount coupons at checkout |
| Image Upload | Upload actual product images instead of URLs |
| Push Notifications | Real-time order status notifications |
| Mobile App | React Native mobile app using the same APIs |
| Advanced Search | Elasticsearch for faster full-text search |
| Recommendation Engine | Suggest products based on browsing history |
| Multi-language Support | Internationalization for regional languages |
| Swagger API Docs | Auto-generated interactive API documentation |
| Unit Tests | JUnit and Mockito test coverage |
| Docker Support | Containerize with Docker and Docker Compose |
| Cloud Deployment | Deploy to AWS or Azure with CI/CD pipeline |

---

## Assumptions

- Vendors must be approved by admin before they can list products
- Cart is stored server-side and persists across devices and sessions
- Orders are automatically split into sub-orders per vendor for independent fulfillment
- Only buyers with a delivered order containing a product can review that product
- Product deletion is a soft delete — products are marked INACTIVE not removed from database
- JWT tokens expire after 24 hours (configurable in application.properties)

---

## Known Limitations

- Images are stored as external URLs (Unsplash/Pexels) not uploaded files
- No payment processing — orders are placed without actual payment
- Email notifications not implemented in current version

---

## Developer

Built as a full stack project demonstrating Spring Boot REST API
development with vanilla JavaScript frontend and MySQL database.
# Maven
target/
*.class
*.jar
*.war

# IntelliJ
.idea/
*.iml
*.iws
*.ipr

# Eclipse
.classpath
.project
.settings/

# OS
.DS_Store
Thumbs.db

# Logs
*.log
logs/

# Environment
application-local.properties