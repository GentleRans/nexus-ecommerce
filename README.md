# NEXUS E-Commerce

A full-stack e-commerce web application built with Java Spring Boot, Thymeleaf, Spring Security, and Spring Data JPA.

## Features
- Product catalog with categories, search, and sorting
- User registration and login
- Session-based shopping cart
- Checkout and order history
- Admin dashboard for products, orders, and users
- Auto-seeded demo catalog and demo accounts

## Tech Stack
- Java 17
- Spring Boot 3.2
- Thymeleaf
- Spring Security
- Spring Data JPA / Hibernate
- Maven
- H2 by default, MySQL optional, PostgreSQL supported for deployment

## Getting Started
### Prerequisites
- Java 17+
- Maven, or an IDE that can run Maven projects

### Default local run
The app is configured to start with an in-memory H2 database by default, so you can run it without setting up MySQL first.

Run with:

```bash
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080
```

The database schema and demo data are created automatically on startup.

### Optional MySQL configuration
If you want to use MySQL instead of H2, set these environment variables before starting the app:

```text
DB_URL=jdbc:mysql://localhost:3306/nexus_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your_mysql_password_here
DB_DRIVER=com.mysql.cj.jdbc.Driver
```

### Render deployment
This repo is now set up for Render with Docker and a managed PostgreSQL database.

Files used for deployment:

- `Dockerfile`
- `docker-entrypoint.sh`
- `render.yaml`

How to deploy:

1. Push this project to GitHub.
2. In Render, create a new Blueprint and point it to the repo.
3. Render will read `render.yaml`, create the web service and PostgreSQL database, and inject the database environment variables automatically.
4. Once the first deploy finishes, open the generated Render URL.

Notes:

- The app reads Render's assigned port via `PORT`.
- H2 stays available for local development, but Render will use PostgreSQL through `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_DRIVER`.
- `docker-entrypoint.sh` converts Render's `postgresql://...` connection string into the JDBC format Spring Boot expects.
- If you do not want Blueprint setup, you can still create a Docker web service manually and set the same environment variables yourself.

### H2 Console
When running with the default H2 setup, the console is available at:

```text
http://localhost:8080/h2-console
```

Use the JDBC URL shown in `src/main/resources/application.properties`.

## Demo Accounts
- Customer: `john@example.com` / `user123`
- Admin: `admin@nexus.com` / `admin123`

## Project Structure
- `src/main/java/com/nexus/ecommerce/config` for security and startup configuration
- `src/main/java/com/nexus/ecommerce/controller` for MVC controllers
- `src/main/java/com/nexus/ecommerce/model` for JPA entities
- `src/main/java/com/nexus/ecommerce/repository` for data access
- `src/main/java/com/nexus/ecommerce/service` for business logic
- `src/main/resources/templates` for Thymeleaf views
- `src/main/resources/static` for CSS and JavaScript
- `src/main/resources/application.properties` for runtime configuration
