# Architecture

The application follows a layered Spring Boot architecture:

1. **Controllers** receive HTTP requests, validate request DTOs and return HTTP responses.
2. **Services** implement business rules and transaction boundaries.
3. **Repositories** use Spring Data JPA to access PostgreSQL.
4. **Entities** represent users, roles, categories, products, carts, orders, payments and inventory.
5. **Security** validates JWT bearer tokens and enforces role-based route access.

## Main flows

### Registration and login

Registration validates the request, assigns `ROLE_USER`, hashes the password with BCrypt and persists the user. Login verifies the password and issues a signed HS256 JWT containing the user's email subject and role claims.

### Cart and checkout

A cart belongs to one user and contains product/quantity rows. Checkout validates the cart and product availability, checks available inventory (`quantity - reservedQuantity`), reserves stock, creates an order snapshot and clears the cart in one transaction.

### Payment and inventory

The payment endpoint simulates a successful payment for a pending order. It updates inventory quantity, releases the corresponding reservation, marks the order paid and stores a transaction reference. This is a demonstration flow, not a payment gateway integration.

## Deployment

Docker Compose starts PostgreSQL and the Spring Boot API. The database uses a named volume. Runtime secrets and database credentials are supplied through a local `.env` file and are excluded from version control.
