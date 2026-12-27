# Online Bookstore Backend

A RESTful backend application for an online bookstore, developed using Java 17 and Spring Boot. The application provides book management, shopping cart operations, inventory validation, order checkout, dummy payment processing, and JWT-based authentication.

## 1. Project Overview

The Online Bookstore Backend provides APIs to manage books, registered users, shopping carts, and customer orders.

The application follows a layered architecture with separate controllers, services, repositories, entities, and DTOs.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot | Backend framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database operations |
| Spring Security | API security |
| JWT | Authentication |
| H2 Database | Database |
| Maven | Build and dependency management |
| JUnit 5 | Unit and integration testing |
| Mockito | Mock-based testing |
| JaCoCo | Code coverage |
| Swagger / OpenAPI | API documentation |

## 3. Features

### Book Management
- Add new books.
- Retrieve all available books.
- Retrieve a book by ID.
- Update book details.
- Delete books.
- Maintain book inventory.

### Shopping Cart
- Add books to the cart.
- View cart details.
- Update item quantities.
- Remove individual items.
- Clear the shopping cart.
- Calculate item subtotals and cart total.
- Validate available inventory.

### Order and Checkout
- Checkout shopping cart items.
- Calculate order totals.
- Process dummy payments.
- Store order information.
- Maintain order status.
- Preserve cart contents when payment fails.

### User Authentication
- User registration.
- User login.
- Password encryption using BCrypt.
- JWT token generation.
- Protected REST API endpoints.

### Exception Handling
- Centralized exception handling.
- Validation error responses.
- Resource-not-found handling.
- Invalid request handling.
- Insufficient inventory handling.

## 4. Project Architecture

```text
online-bookstore
│
├── src
│   ├── main
│   │   ├── java/com/amrita/online_bookstore
│   │   │   ├── book
│   │   │   ├── cart
│   │   │   ├── order
│   │   │   ├── user
│   │   │   ├── exception
│   │   │   └── config
│   │   │
│   │   └── resources
│   │       └── application.properties
│   │
│   └── test
│       └── java/com/amrita/online_bookstore
│
├── pom.xml
└── README.md
```

## 5. Running the Application

### Prerequisites
- Java 17 or later.
- Maven (or the included Maven Wrapper).
- IntelliJ IDEA or another Java IDE.

### Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd online-bookstore
```

### Run the Application

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## 6. API Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## 7. Database

The application uses the H2 in-memory database.

H2 console (when enabled):

```text
http://localhost:8080/h2-console
```

Database configuration is maintained in:

```text
src/main/resources/application.properties
```

## 8. Testing

The project includes unit tests and integration tests using JUnit 5, Mockito, Spring Boot testing support, and MockMvc.

Run all tests:

```bash
./mvnw clean test
```

Run the complete Maven verification lifecycle:

```bash
./mvnw clean verify
```

## 9. Code Coverage

Code coverage is measured using JaCoCo.

The latest recorded coverage report showed:

- Instruction coverage: 91%
- Branch coverage: 83%
- Class coverage: 37 out of 37

Generate the report:

```bash
./mvnw clean verify
```

Open the report:

```text
target/site/jacoco/index.html
```

## 10. Security

- Passwords are encrypted using BCrypt.
- JWT is used for authentication.
- Protected API endpoints require authentication.
- Registration and login endpoints are publicly accessible.

## 11. Future Enhancements

- Integration with a real payment gateway.
- Persistent production database.
- Role-based access control.
- Order cancellation and refund support.
- Frontend integration.

## 12. Author

Developed as an Online Bookstore Backend project using Java and Spring Boot.