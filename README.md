# PackFlow Operations

Java 17 Swing desktop application for packaging catalogue, client, inventory, order, delivery, reporting, and email notification workflows using Microsoft SQL Server, JDBC, and Gmail SMTP.

## Features

- Product catalogue CRUD with price and eco-rating
- Client CRUD with contact validation
- Inventory tracking, reorder levels, stock-in history, and low-stock alerts
- Delivery agent CRUD with vehicle details
- Order creation with multiple items and automatic totals
- Delivery assignment and delivery status tracking
- Monthly sales, revenue, inventory, and low-stock reports
- Email notifications for dispatched client orders and newly assigned deliveries
- Config-driven database and SMTP settings

## Task Allocation Reference

Use these task numbers in your registration form task allocation table:

1. Manage Product Catalogue
2. Manage Clients
3. Manage Stock / Inventory
4. Manage Delivery Agents
5. Process Client Orders
6. Assign Delivery Agents to Orders
7. Generate Monthly Sales & Inventory Reports
8. Send Email Notifications to Clients
9. Send Email Notifications to Delivery Agents

## Project Structure

```text
packaging-management-app/
├── config/
│   └── application.properties.template
├── sql/
│   ├── create_database.sql
│   └── seed_data.sql
├── src/main/java/com/ouchi/packaging/
│   ├── App.java
│   ├── dao/
│   ├── exception/
│   ├── model/
│   ├── service/
│   ├── ui/
│   └── util/
├── pom.xml
└── README.md
```

## Prerequisites

- JDK 17
- Maven 3.9+
- Microsoft SQL Server
- SQL Server JDBC connectivity enabled

## Database Setup

1. Run [sql/create_database.sql](sql/create_database.sql).
2. Run [sql/seed_data.sql](sql/seed_data.sql).
3. Update the database settings in `config/application.properties`.
4. Use `config/application.properties.template` as the reference copy if you want to reset the config file later.

### Connection String Options

You can configure SQL Server in any one of these ways:

1. Paste your ADO-style SQL Server connection string into:
   `DB_SQLSERVER_CONNECTION_STRING=...`

2. Paste a JDBC URL into:
   `DB_JDBC_URL=jdbc:sqlserver://...`

3. Fill these separate fields:
   - `DB_SERVER`
   - `DB_DATABASE`
   - `DB_USER`
   - `DB_PASSWORD`
   - `DB_INTEGRATED_SECURITY`
   - `DB_ENCRYPT`
   - `DB_TRUST_SERVER_CERTIFICATE`

Example ADO-style string supported by the app:

```properties
DB_SQLSERVER_CONNECTION_STRING=Data Source=.;Initial Catalog=JsDb;User ID=DB;Password=123;Trust Server Certificate=True
```

## Email Setup

1. Copy `src/main/resources/application.properties.template` into `config/application.properties` if you need a clean template to start from.
2. Keep using your real runtime file at `config/application.properties`.
3. Paste your Gmail address into `smtp.username`.
4. Paste your Gmail App Password into `smtp.password`.
5. Do not use your normal Gmail password. Gmail SMTP should be used with an App Password only.
6. Keep `smtp.host=smtp.gmail.com`, `smtp.port=587`, and `smtp.tls=true`.

Example:

```properties
smtp.host=smtp.gmail.com
smtp.port=587
smtp.username=sulakshana.asus1@gmail.com
smtp.password=PASTE_GMAIL_APP_PASSWORD_HERE
smtp.from=sulakshana.asus1@gmail.com
smtp.tls=true
```

The application sends emails from the service layer. If an email fails, the app logs the error and continues without crashing.

## Default Login

After running the seed script:

- Username: `admin`
- Password: `admin123`

## Build and Run

```bash
mvn clean compile
mvn exec:java
```

## Notes

- Product, client, and delivery agent delete operations are implemented as soft deletes by toggling `active_status`.
- Order totals are computed in the service layer before persistence.
- Order creation and stock-in updates use transactions.
- Email sending is called from the service layer, not from Swing UI classes.
- The Settings screen can reload config and test database connectivity.
