# Advanced E-Commerce Backend System

A RESTful e-commerce backend application built using Java 21, Spring Boot, Spring Data JPA, Spring Security, JWT authentication, and PostgreSQL.

## Features

### Authentication and Authorization
- User registration and login
- JWT-based authentication
- BCrypt password encryption
- Role-based access control (USER and ADMIN)

### Product and Category Management
- Create, retrieve, update, and delete products
- Product search by name
- Category-based filtering
- Pagination and sorting
- Soft deletion of products

### Shopping Cart and Orders
- Add, update, retrieve, and remove cart items
- Calculate cart totals
- Checkout and order creation
- Retrieve individual orders and order history

### Payment
- Simulated payment processing
- Payment transaction references
- Order payment status management

### Inventory Management
- Stock updates and restocking
- Available stock calculation
- Stock reservation during checkout
- Optimistic locking
- Low-stock monitoring

### Admin Analytics
- User and product counts
- Order statistics
- Revenue calculation
- Low-stock product count

### API Documentation and Monitoring
- Swagger UI and OpenAPI documentation
- Spring Boot Actuator health and metrics endpoints
- Centralized exception handling

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database operations |
| Spring Security | Application security |
| JWT | Authentication |
| PostgreSQL 16 | Relational database |
| Hibernate | ORM |
| Maven | Build and dependency management |
| Docker Compose | Database and application containerization |
| Swagger / OpenAPI | API documentation |
| JUnit 5 and Mockito | Automated testing |

## Project Structure

```text
ecommerce-backend/
├── .github/
│   └── workflows/
│       └── ci.yml
├── docs/
│   ├── API.md
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── DEPLOYMENT.md
│   ├── SECURITY.md
│   └── TESTING.md
├── postman/
│   └── Ecommerce-Backend.postman_collection.json
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   └── test/
├── .env.example
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Prerequisites

- Java 21
- Docker Desktop
- Maven Wrapper

## Database and Environment Setup

Configure the required environment variables in a local `.env` file using `.env.example` as a reference.

Start the application and PostgreSQL using Docker Compose:

```bash
docker compose up -d --build
```

## Run the Application Locally

Start PostgreSQL separately, configure the required environment variables, and run:

```bash
./mvnw spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Documentation

Once the application is running, access Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## Main API Endpoints

| Module | Endpoint | Method |
|---|---|---|
| Register | `/api/auth/register` | POST |
| Login | `/api/auth/login` | POST |
| Current user | `/api/auth/me` | GET |
| Categories | `/api/categories` | GET, POST |
| Products | `/api/products` | GET, POST |
| Product search | `/api/products/search` | GET |
| Shopping cart | `/api/cart` | GET |
| Add cart item | `/api/cart/items` | POST |
| Checkout | `/api/orders/checkout` | POST |
| Order history | `/api/orders` | GET |
| Payment | `/api/payments/orders/{orderId}` | POST |
| Inventory | `/api/admin/inventory` | GET |
| Admin analytics | `/api/admin/analytics/overview` | GET |

Protected endpoints require a valid JWT bearer token. Administrative endpoints require the ADMIN role.

## Testing

Run the complete test suite:

```bash
./mvnw clean test
```

Current automated test coverage includes:

- Application context loading
- Product service tests
- Cart service tests

Latest verified result: **17 tests passed with zero failures.**

## Payment Simulation

This project implements simulated payment processing for demonstration purposes. It does not integrate with an actual payment gateway or process real card transactions.

## Database

PostgreSQL is used to persist users, roles, products, categories, carts, orders, payments, and inventory information.

## Documentation

Additional technical documentation is available in the `docs/` directory:

- API specifications
- Application architecture
- Database design
- Security implementation
- Deployment guide
- Testing strategy

## Future Improvements

- Expand automated test coverage across all services and controllers
- Add API rate limiting
- Add advanced product filtering
- Integrate a real payment gateway
- Add CI/CD automation
- Expand monitoring and application metrics

## Author

Vunnam Niranjan Kumar

B.Tech – Artificial Intelligence and Data Science (2025)
