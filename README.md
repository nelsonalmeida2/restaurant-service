# 🍴 Restaurant Service

**Restaurant Service** is a core microservice of the **Food Delivery System**, responsible for managing restaurant profiles, menus, and booking slots.

This service exposes a **REST API** for external integration and documentation.

---

## 🌐 Microservices Ecosystem

This service is part of a larger **Food Delivery System**. You can explore the other components of the architecture below:

| Service | Responsibility | Repository |
| :--- | :--- | :--- |
| **🍴 Restaurant Service** | Manages restaurant profiles, menus, and slots. | [View Repo](https://github.com/nelsonalmeida2/restaurant-service) |
| **📅 Reservation Service** | Handles table bookings and real-time availability. | [View Repo](https://github.com/nelsonalmeida2/reservation-service) |
| **💳 Payment Service** | Processes transactions and manages payment states. | [View Repo](https://github.com/nelsonalmeida2/payment-service) |
| **🔔 Notification Service** | Dispatches Email/SMS notifications via Kafka events. | [View Repo](https://github.com/nelsonalmeida2/notification-service) |
| **🎡 Shared Infra** | Central Kafka broker and infrastructure setup. | [View Repo](https://github.com/nelsonalmeida2/food-delivery-infra) |

---

## 🛠️ Tech Stack

- **Java 23**
- **Spring Boot 3.4.4**
- **PostgreSQL 17**
- **Flyway** (Database migrations)
- **OpenFeign** (Declarative REST client)
- **SpringDoc OpenAPI** (Swagger documentation)
- **Docker & Docker Compose**

---

## 🚀 Getting Started

### 1. Prerequisites

- Docker & Docker Desktop installed
- Shared Docker network created:

```bash
docker network create store-network
```

---

### 2. Environment Configuration

The project already includes a `.env` file in the repository.  
No additional setup is required.

The following variables are used:

```env
PORT=8081
APPLICATION_NAME=restaurant-service

POSTGRES_DB=restaurant_db
POSTGRES_USER=restaurant_user
POSTGRES_PASSWORD=restaurant_secure_password_2024

PGADMIN_DEFAULT_EMAIL=admin@example.com
PGADMIN_DEFAULT_PASSWORD=admin
```

---

### 3. Run with Docker Compose

```bash
docker compose up -d --build
```

---

## 📦 Services & Access

| Service    | URL / Access                          | Description                   |
|------------|----------------------------------------|-------------------------------|
| REST API   | http://localhost:8081                 | Main REST entry point         |
| Swagger UI | http://localhost:8081/swagger-ui.html | Interactive API documentation |
| PgAdmin    | http://localhost:7777                 | Database management UI        |

---

## ⚙️ Configuration

### Key Ports

- **8081** — REST Web traffic
- **7777** — PgAdmin dashboard

---

## 🗄️ Database Migrations

Database migrations are managed using **Flyway**.

- SQL scripts location:

```text
./migrations
```

- Migrations are automatically applied to `restaurant_db` on startup.

---

## 👤 Author

**Nelson Almeida**

- 🌐 **Website:** [nelsonalmeida.pt](https://nelsonalmeida.pt)
- 🐙 **GitHub:** [nelsonalmeida2](https://github.com/nelsonalmeida2)

---

> This project is for **educational and portfolio purposes**.

