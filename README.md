# Library Management System

A backend application built using **Spring Boot** that provides REST APIs for managing library operations. The system allows users to register, authenticate securely, and manage books with **JWT authentication** and **role-based access control**.

## 🚀 Features

- User Registration and Login
- JWT-based Authentication
- Role-Based Authorization
- Add, Update, Delete, and View Books
- Search Books
- Global Exception Handling
- RESTful API Design
- MySQL Database Integration
- JPA/Hibernate ORM
- Unit Testing using JUnit and Mockito


## 🛠️ Technologies Used

### Backend
- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- REST APIs

### Database
- MySQL

### Security
- JWT (JSON Web Token)
- Role-Based Access Control

### Build Tool
- Maven

### Testing
- JUnit
- Mockito
- Spring Boot Test


## 📂 Project Structure

```
src/main/java/com/library/inventory

├── controller        # REST Controllers
├── service           # Business Logic Layer
├── repository        # Database Access Layer
├── model             # Entity Classes
├── dto               # Data Transfer Objects
├── security          # JWT and Security Configuration
├── exception         # Global Exception Handling
└── LibraryApplication.java
```

## 🔐 Authentication Flow

1. User registers with username, email, and password.
2. User logs in using valid credentials.
3. Server validates the user and generates a JWT token.
4. The token is used to access protected APIs.


## 📌 API Endpoints

### Authentication APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | User login |


### Book APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books` | Get all books |
| GET | `/api/books/{id}` | Get book by ID |
| POST | `/api/books` | Add new book |
| PUT | `/api/books/{id}` | Update book |
| DELETE | `/api/books/{id}` | Delete book |


## ⚙️ Setup and Installation

### 1. Clone Repository

```bash
git clone https://github.com/Garima53/-Library__Management.git
```

### 2. Navigate to Project Directory

```bash
cd -Library__Management
```

### 3. Configure Database

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_management
spring.datasource.username=root
spring.datasource.password=your_password
```

Create database:

```sql
CREATE DATABASE library_management;
```


### 4. Run Application

Using Maven:

```bash
mvn spring-boot:run
```

or

```bash
./mvnw spring-boot:run
```


## 🧪 Running Tests

Run:

```bash
mvn test
```


## 🔮 Future Enhancements

- Book issue and return management
- Fine calculation system
- Admin dashboard
- Email notifications
- Frontend integration using Angular/React


## 👩‍💻 Author

**Garima Gupta**

GitHub:  
https://github.com/Garima53


## 📄 License

This project is developed for learning and demonstration purposes.
