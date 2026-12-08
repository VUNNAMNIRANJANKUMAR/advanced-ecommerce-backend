# API reference

Base URL: `http://localhost:8080`. Unless marked Public, requests require `Authorization: Bearer <JWT>`.

## Authentication

### Register — `POST /api/auth/register` (Public)

```json
{
  "firstName": "Test",
  "lastName": "User",
  "email": "test@example.com",
  "password": "ChangeMe123!"
}
```

### Login — `POST /api/auth/login` (Public)

```json
{
  "email": "test@example.com",
  "password": "ChangeMe123!"
}
```

The response contains `accessToken`, `tokenType`, `expiresIn` and a message. Use the token as a bearer token.

### Current user — `GET /api/auth/me`

Returns the JWT subject and role claims.

## Products and categories

- `GET /api/products?page=0&size=10&sort=name,asc`
- `GET /api/products/{id}`
- `GET /api/products/search?name=headphones`
- `GET /api/products/category/{categoryId}`
- `POST /api/products` (ADMIN)
- `PUT /api/products/{id}` (ADMIN)
- `DELETE /api/products/{id}` (ADMIN; soft delete)
- `GET /api/categories`
- `GET /api/categories/{id}`
- `POST /api/categories` (ADMIN)
- `PUT /api/categories/{id}` (ADMIN)
- `DELETE /api/categories/{id}` (ADMIN)

Product write request:

```json
{
  "name": "Wireless Headphones",
  "description": "Bluetooth headphones",
  "sku": "ELEC-HEAD-001",
  "price": 2499.99,
  "categoryId": 2
}
```

## Cart

- `POST /api/cart/items` with `{"productId":1,"quantity":2}`
- `GET /api/cart`
- `PUT /api/cart/items/{productId}?quantity=3`
- `DELETE /api/cart/items/{productId}`

Quantity must be between 1 and 100 per cart line.

## Orders and payments

### Checkout — `POST /api/orders/checkout`

```json
{
  "shippingAddress": "12 Example Street",
  "shippingCity": "Hyderabad",
  "shippingPostalCode": "500001",
  "shippingCountry": "India"
}
```

- `GET /api/orders?page=0&size=10`
- `GET /api/orders/{orderId}` (owner only)
- `POST /api/payments/orders/{orderId}` with `{"paymentMethod":"UPI"}` (owner only)

Accepted simulated payment methods: `UPI`, `CARD`, `NET_BANKING`.

## Admin

- `GET /api/admin/inventory?page=0&size=10`
- `GET /api/admin/inventory/low-stock?threshold=10`
- `PUT /api/admin/inventory/products/{productId}` with `{"quantity":50}`
- `POST /api/admin/inventory/products/{productId}/restock` with `{"quantity":20}`
- `GET /api/admin/analytics/overview`

## Error response

Errors use a JSON object containing `timestamp`, `status`, `error` and `message`. Validation errors may also include `validationErrors`. Common statuses are 400 (invalid request), 401 (missing/invalid authentication), 403 (insufficient role), 404 (missing resource), 409 (database/optimistic-lock conflict) and 500 (unexpected server error).
