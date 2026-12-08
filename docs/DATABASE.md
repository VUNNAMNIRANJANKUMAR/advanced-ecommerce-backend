# Database Design

## Overview

The application uses PostgreSQL 16 with Spring Data JPA and Hibernate.
Entity mappings define the database tables and relationships. Hibernate
updates the schema using the configured `ddl-auto` setting.

## Database Entities

| Entity / Table | Main fields |
|---|---|
| User | id, firstName, lastName, email, password, enabled |
| Role | id, roleName |
| Address | id, street, city, state, postalCode, country, user_id |
| Category | id, name, description |
| Product | id, name, description, sku, price, category_id |
| Inventory | id, product_id, quantity, version |
| Cart | id, user_id |
| CartItem | id, cart_id, product_id, quantity |
| Order | id, orderNumber, user_id, totalAmount, status, shippingAddress, shippingCity, shippingPostalCode, shippingCountry, createdAt |
| OrderItem | id, order_id, product_id, productName, unitPrice, quantity, subtotal |
| Payment | id, order_id, amount, paymentMethod, status, transactionReference, paymentDate |

## Relationships

- User and Role: Many-to-many through `user_roles`.
- User and Address: One-to-many.
- User and Cart: One-to-one.
- Cart and CartItem: One-to-many.
- CartItem and Product: Many-to-one.
- Product and Category: Many-to-one.
- Product and Inventory: One-to-one.
- User and Order: One-to-many.
- Order and OrderItem: One-to-many.
- OrderItem and Product: Many-to-one.
- Order and Payment: One-to-many.

## Constraints and Indexes

- `user_roles` has a unique constraint on `user_id` and `role_id`.
- `cart_items` has a unique constraint on `cart_id` and `product_id`.
- A cart's `user_id` is unique.
- An inventory record's `product_id` is unique.
- Order numbers are unique.
- Payment transaction references are unique.
- Orders have indexes on `user_id` and `status`.
- Payments have indexes on `order_id` and `status`.
- Inventory uses a version field for optimistic locking.

## Schema Management

JPA entity annotations define the tables, columns, relationships, and
constraints. The default Hibernate setting is `ddl-auto=update`.

The `schema.sql` and `data.sql` files are currently empty. Database
schema generation is handled by Hibernate rather than these SQL files.
