# Deployment Guide

## Prerequisites

- Java 21
- Docker Desktop
- Docker Compose
- Git

## Environment Configuration

Create a local `.env` file in the project root.

Configure the following variables:

- `POSTGRES_DB`
- `POSTGRES_USER`
- `DB_PASSWORD`
- `DB_URL`
- `DB_USERNAME`
- `JWT_SECRET`
- `JWT_EXPIRATION`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`
- `CORS_ALLOWED_ORIGINS`
- `SHOW_SQL`

Use strong database and administrator credentials. Generate a cryptographically secure random value for `JWT_SECRET`.

Do not commit `.env` to Git. Use `.env.example` as a reference for the required configuration variables.

### Database Configuration

The database connection URL depends on how the application is running:

- **Docker Compose:** Use the PostgreSQL service name as the database host, for example `jdbc:postgresql://postgres:5432/ecommerce_db`.
- **Local execution:** Use `localhost`, for example `jdbc:postgresql://localhost:5432/ecommerce_db`.

Ensure that `DB_USERNAME` and `DB_PASSWORD` match the PostgreSQL credentials configured for the database.

If you change the PostgreSQL credentials after the database volume has already been initialized, update the existing database user's credentials as required. Changing environment variables alone does not modify an existing database user.

## Deploy with Docker Compose

Build and start the application and PostgreSQL:

```bash
docker compose up -d --build
```

Check running containers:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f app
```

View database logs:

```bash
docker compose logs -f postgres
```

## Verify Deployment

Application base URL:

`http://localhost:8080`

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

Health endpoint:

`http://localhost:8080/actuator/health`

The health endpoint should return a status of `UP` when the application is healthy.

## Stop the Application

Stop containers without deleting persistent database data:

```bash
docker compose down
```

PostgreSQL data is stored in the named Docker volume `postgres_data`.

Do not use `docker compose down -v` unless you intentionally want to delete the persistent database volume and its data.

## Run Without Docker

Start PostgreSQL separately and configure the required environment variables.

Load the local `.env` variables into the terminal session before starting the application:

```bash
set -a
source .env
set +a
```

For local execution, ensure `DB_URL` points to `localhost` rather than the Docker service hostname.

Then run:

```bash
./mvnw spring-boot:run
```

When running through an IDE such as Eclipse, configure the required environment variables in the application's Run Configuration.

## Security Notes

- Keep credentials in environment variables.
- Never commit `.env` or production secrets.
- Use HTTPS and managed secrets in production.
- Configure database backups before production deployment.
