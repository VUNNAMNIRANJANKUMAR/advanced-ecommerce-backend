# Security notes

- Passwords are hashed with BCrypt; plaintext passwords must never be stored or logged.
- JWTs are signed with HS256. `JWT_SECRET` must be a base64-encoded, cryptographically random key of at least 32 bytes. Generate one with `openssl rand -base64 32`.
- Keep `.env` out of Git. Rotate any credential that has ever been committed or shared.
- The startup initializer creates the USER and ADMIN roles and creates an initial administrator account using ADMIN_EMAIL and ADMIN_PASSWORD from the environment. Existing accounts are not modified.
- Admin routes under `/api/admin/**` require `ROLE_ADMIN`; product/category write operations also require ADMIN.
- CORS allowed origins are configured through `CORS_ALLOWED_ORIGINS`. Do not use wildcard origins for credentialed browser applications.
- Actuator health details are not shown to anonymous callers.
- HTTPS, secret management, database backups, rate limiting, audit logging and versioned database migrations should be configured for production.

## Grant ADMIN to a development account

Register the account normally, then run this SQL against the development database using the email address of the account you control:

```sql
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.role_name = 'ROLE_ADMIN'
WHERE u.email = 'admin@example.com'
ON CONFLICT (user_id, role_id) DO NOTHING;
```

This SQL is for controlled local development only. Do not expose role assignment as a public API.
