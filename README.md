# Hisab Kitab — React + Java Web Project

A beginner-friendly web version of the supplied Hisab Kitab Java console project. The original nine Java source files are preserved in `original-java/Source_Code/`. The web application is separate and uses React for the browser interface and Java Spring Boot for HTTP endpoints and CSV storage.

## Features in this version

- Shopkeeper registration and login (one account per local workspace, matching the recent project decision).
- Dashboard summaries: product types, units in stock, outstanding Khata credit, customers, low-stock count, recorded purchases and payments.
- Inventory: add, view, search, edit price/name/stock, delete, and low-stock status.
- Customer Khata: add and view customers, record a product purchase, deduct stock, receive a payment, and calculate balance.
- Activity history: view recorded events and amounts.
- CSV persistence in `backend/data/`.
- Responsive sidebar and mobile layout with cream/white surfaces and forest-green accents.

## Requirements

- Java 17 or newer.
- Maven 3.8 or newer.
- Node.js 20 or newer and npm.
- Internet access on first frontend install so npm can download React/Vite packages.

## Run the backend

Open a terminal in the `backend` folder:

```bash
mvn spring-boot:run
```

The Java API starts at `http://localhost:8080`. You can check it at `http://localhost:8080/api/health`.

## Run the frontend

Open a second terminal in the `frontend` folder:

```bash
npm install
npm run dev
```

Open the local Vite URL shown in the terminal, normally `http://localhost:5173`.

Keep the backend terminal running while using the website.

## First login

1. Open the web page.
2. Select **Create an account**.
3. Enter the shopkeeper name, shop name, username (at least 8 letters/numbers), and password (at least 8 characters).
4. Sign in using the new credentials.

Only one account can register in this starter version. All inventory, customers, and history belong to the one local shop workspace. This avoids multiple accounts seeing the same shared records.

## Data files

The Java backend owns these files:

- `backend/data/products.csv`
- `backend/data/khata.csv`
- `backend/data/shopkeeper.csv`
- `backend/data/history.csv`

The included CSVs start empty (header-only where the original format has a header). The web application writes to these backend files, not to `original-java/`.

**Back up `backend/data/` before replacing the project or changing CSV formats.** The original source and CSV files are retained separately in `original-java/` and are not modified by the web application.

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register the first shopkeeper |
| POST | `/api/auth/login` | Check username/password |
| GET | `/api/dashboard` | Dashboard summaries |
| GET/POST | `/api/products` | List/add products |
| PUT/DELETE | `/api/products/{id}` | Update/delete product |
| GET | `/api/products/low-stock` | Products with stock <= 5 |
| GET/POST | `/api/customers` | List/add customers |
| GET | `/api/customers/{id}` | Customer details |
| POST | `/api/customers/{id}/purchase` | Record purchase and deduct stock |
| POST | `/api/customers/{id}/payment` | Receive payment and reduce balance |
| GET | `/api/history` | Activity history |

## Important scope and limitations

- This is a local classroom/demo application, not a production multi-user service.
- The original code stores plain-text passwords. This web starter preserves compatibility with that simple CSV account format; do not use a real or reused password.
- The login response is used by the frontend to show the shop profile. This starter does not implement production-grade sessions, authorization, CSRF protection, or password hashing.
- The project keeps the original single shared CSV data model. The UI enforces one account to avoid the known shared-data/multiple-account issue.
- CSV values use the simple comma-separated format from the original project. User inputs containing commas are rejected/cleaned rather than fully quoted using a general CSV library.
- A purchase is recorded as a Khata purchase, matching the original console flow. It is not a separate cash-sale feature.
- Profit, cost margin, supplier analytics, and cash-versus-credit sales are not available because the original data does not store those values.
- The current console baseline does not have a Settings page. A Settings page is not fabricated here.
- No real customer/product data was present in the supplied archive, so the included data folder is empty except for CSV headers.

## Project folders

- `frontend/` — React + Vite user interface.
- `backend/` — Java Spring Boot API and CSV storage.
- `backend/data/` — data used by the web application.
- `original-java/` — untouched copy of the supplied nine-class Java console source and original CSV files.
- `PROJECT_HANDOVER/` — the eight handover Markdown documents.

## Basic test checklist

1. Register the first shopkeeper and log in.
2. Add a product with a price and stock quantity.
3. Add a customer.
4. Record a purchase for that customer; confirm inventory stock decreases and Khata balance increases.
5. Receive a partial payment; confirm paid amount increases and balance decreases.
6. Check Activity History for product, customer, purchase, and payment events.
7. Stop and restart the backend; confirm products and customer balances remain saved.
8. Try to register a second account; the application should reject it.
