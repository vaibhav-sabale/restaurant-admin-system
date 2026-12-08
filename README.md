# Restaurant Admin & Order Management System

Full-stack Restaurant Admin Dashboard built with **React.js (Vite)**, **Java Spring Boot**, and **MySQL**.

## Architecture

- **`database/`** — MySQL schema (`schema.sql`) and realistic sample data (`seed.sql`) defining `food_items`, `orders`, and `order_items` with foreign-key relationships.
- **`backend/`** — Java 21 / Spring Boot 3.4 REST API with JPA/Hibernate, Bean Validation, global exception handling, CORS configuration, and automated tests.
- **`frontend/`** — React 18 + Vite Admin Dashboard with live metrics, status filters, customer/order ID search, order detail drawer, inline & modal status updates, new order creation, and toast notifications.

---

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/orders` | List all orders (optional `?status=` and `?search=` query params) |
| `GET` | `/api/orders/status/{status}` | Filter orders by status (`PENDING`, `CONFIRMED`, `PREPARING`, `READY`, `DELIVERED`, `CANCELLED`, or `ALL`) |
| `GET` | `/api/orders/{id}` | Retrieve full order details including food items and quantities |
| `PATCH` / `PUT` | `/api/orders/{id}/status` | Update order status in the database (`{"status": "PREPARING"}`) |
| `POST` | `/api/orders` | Create a new validated customer order |
| `GET` | `/api/orders/stats` | Retrieve total orders, active count, revenue totals, and per-status counts |
| `GET` | `/api/menu-items` | List available menu food items |
| `GET` | `/api/health` | Service health check |

---

## Local Setup

### 1. MySQL Database

Run the SQL scripts (or let Spring Boot create the schema & seed sample rows automatically via `createDatabaseIfNotExist=true`):

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

### 2. Spring Boot Backend

```bash
cd backend
export DB_URL="jdbc:mysql://localhost:3306/restaurant_orders?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

> **Quick H2 Preview Mode** (without local MySQL):
> `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

Backend runs on `http://localhost:8080`.

### 3. React Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173` and proxies `/api` requests to `http://localhost:8080`.

---

## Deployment Guide (Netlify / Vercel + Cloud Backend & MySQL)

Netlify and Vercel host static/Vite frontends (React SPA), while the Spring Boot API and MySQL database run on a Java/container host such as **Railway**, **Render**, or **Fly.io**.

### Step 1: Deploy MySQL + Spring Boot Backend

1. Provision a MySQL database (e.g., Railway MySQL, Aiven, or AWS RDS) and optionally run `database/schema.sql` and `database/seed.sql`.
2. Deploy `backend/` using the included `backend/Dockerfile` with environment variables:
   - `DB_URL` — JDBC MySQL connection string
   - `DB_USERNAME` — database username
   - `DB_PASSWORD` — database password
   - `CORS_ALLOWED_ORIGINS` — e.g. `https://your-app.netlify.app,https://your-app.vercel.app`
3. Verify `https://<your-backend-domain>/api/health` returns `{"status":"UP", ...}`.

### Step 2: Deploy Frontend to Netlify or Vercel

- **Netlify**: `netlify.toml` at the repository root is pre-configured (`base = "frontend"`, `command = "npm run build"`, `publish = "dist"`, plus SPA redirect).
- **Vercel**: Root `vercel.json` (and `frontend/vercel.json`) are pre-configured for SPA routing and `frontend/dist` output.
- Set one environment variable in Netlify/Vercel before deploying:
  - `VITE_API_BASE_URL=https://<your-backend-domain>/api`
