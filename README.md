# Library Management System

A full-stack Library Inventory application built with **Spring Boot** (backend) and **vanilla HTML/CSS/JS** (frontend). It provides secure REST APIs for managing books with JWT authentication and role-based access control.

---

## Tech Stack

| Layer      | Technology                                  |
|------------|---------------------------------------------|
| Backend    | Java 25, Spring Boot 4.1.0                  |
| Security   | Spring Security, JWT (jjwt 0.12.6)          |
| Database   | MySQL, Spring Data JPA / Hibernate          |
| Validation | Jakarta Bean Validation                     |
| Build      | Maven                                       |
| Frontend   | HTML5, CSS3, Vanilla JavaScript             |
| Testing    | JUnit 5, Mockito, Spring Security Test      |

---

## Project Structure

```
demo/
└── src/main/java/com/library/inventory/
    ├── controller/         # REST endpoints (AuthController, BookController)
    ├── service/            # Business logic (BookService, UserService)
    ├── repository/         # Spring Data JPA repositories
    ├── model/              # JPA entities (Book, User, Role)
    ├── dto/                # Request/response DTOs
    ├── security/           # JWT filter, JWT utility, SecurityConfig
    ├── exception/          # GlobalExceptionHandler + custom exceptions
    └── LibraryApplication.java

library-frontend/
    ├── index.html          # Single-page frontend UI
    ├── script.js           # API calls, auth flow, CRUD logic
    └── style.css           # Styles
```

---

## Features

- User registration and login with JWT-based authentication
- Role-based access control — `ADMIN` can create, update, and delete books; unauthenticated users can read
- Full CRUD for books (title, author, ISBN, category, quantity, price)
- ISBN uniqueness enforcement (duplicate detection)
- Input validation with meaningful error messages
- Global exception handling (validation errors, not-found, conflict, generic)
- CORS configured to allow all origins (ready for frontend integration)
- Stateless sessions (no server-side session state)
- Vanilla JS frontend with live search, inventory stats, and toast notifications
- Low-stock visual indicator (quantity ≤ 2)

---

## Role Behaviour

> **Note:** Currently, every registered user is automatically granted the `ADMIN` role. In a production system you'd default new users to `VIEWER` and have an existing admin promote them.

| Action                  | VIEWER / unauthenticated | ADMIN |
|-------------------------|:------------------------:|:-----:|
| GET /api/books          | ✅                        | ✅    |
| GET /api/books/{id}     | ✅                        | ✅    |
| POST /api/books         | ❌                        | ✅    |
| PUT /api/books/{id}     | ❌                        | ✅    |
| DELETE /api/books/{id}  | ❌                        | ✅    |

---

## API Reference

### Auth

| Method | Endpoint              | Auth required | Description       |
|--------|-----------------------|:-------------:|-------------------|
| POST   | `/api/auth/register`  | No            | Register new user |
| POST   | `/api/auth/login`     | No            | Login, get token  |

**Register request body**
```json
{
  "username": "alice",
  "password": "secret123"
}
```
> Password must be at least 6 characters.

**Login response**
```json
{
  "token": "<JWT>",
  "username": "alice",
  "role": "ADMIN"
}
```

### Books

| Method | Endpoint            | Auth required     | Description       |
|--------|---------------------|:-----------------:|-------------------|
| GET    | `/api/books`        | No                | Get all books     |
| GET    | `/api/books/{id}`   | No                | Get book by ID    |
| POST   | `/api/books`        | Bearer (ADMIN)    | Add new book      |
| PUT    | `/api/books/{id}`   | Bearer (ADMIN)    | Update book       |
| DELETE | `/api/books/{id}`   | Bearer (ADMIN)    | Delete book       |

**Book request/response body**
```json
{
  "title":    "Clean Code",
  "author":   "Robert C. Martin",
  "isbn":     "9780132350884",
  "category": "Programming",
  "quantity": 5,
  "price":    499.00
}
```

ISBN must be 10–17 digits (hyphens allowed). Quantity cannot be negative. Price must be > 0.

**Error response shape**
```json
{
  "status":  400,
  "error":   "Validation Failed",
  "message": "One or more fields are invalid",
  "details": ["Title is required", "Price must be greater than 0"]
}
```

---

## Setup & Installation

### Prerequisites

- Java 25+
- Maven 3.8+
- MySQL 8+

### 1. Clone the repository

```bash
git clone https://github.com/Garima53/-Library__Management.git
cd -Library__Management/demo
```

### 2. Create the database

```sql
CREATE DATABASE library_db;
```

> The application uses `createDatabaseIfNotExist=true` in the JDBC URL, so the DB is created automatically on first run if the MySQL user has permission to create databases.

### 3. Configure credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password

jwt.secret=<base64-encoded-secret>
jwt.expiration-ms=86400000
```

> Replace `your_password` with your MySQL password. Generate a secure JWT secret with:
> ```bash
> openssl rand -base64 64
> ```

### 4. Run the backend

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

### 5. Run the frontend

Open `library-frontend/index.html` directly in a browser, or serve it with any static file server:

```bash
# Python 3
python -m http.server 5500 --directory library-frontend
```

Then visit `http://localhost:5500`.

---

## Running Tests

```bash
mvn test
```

Tests cover `BookService` (unit, with Mockito) and `BookController` (slice test with `@WebMvcTest` and Spring Security).

---

## Sample SQL

A helper file `src/main/resources/queries.sql` contains a sample `INSERT` to seed your database manually:

```sql
USE library_db;

INSERT INTO books (title, author, category, isbn, price, quantity)
VALUES ('Java Complete Reference', 'Herbert Schildt', 'Programming', 'ISBN101', 599.00, 5);
```

---

## Known Limitations & Future Improvements

- All registered users currently receive `ADMIN` role — add an admin-only promotion endpoint to address this
- No email field on `User` — useful for notifications and password reset
- No pagination on `GET /api/books` — add `Pageable` support for large collections
- Book issue / return tracking and fine calculation
- Admin dashboard with analytics
- Email notifications
- Password reset flow
- Refresh token support

---

## Author

**Garima Gupta** — [GitHub @Garima53](https://github.com/Garima53)

---

## License

This project is developed for learning and demonstration purposes.
