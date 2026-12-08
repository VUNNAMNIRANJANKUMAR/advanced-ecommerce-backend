# Deployment Guide

## Prerequisites

- Java 21
- Docker Desktop
- Docker Compose
- Git

## Environment Configuration

Create a local `.env` file in the project root.

Configure the following variables:

- POSTGRES_DB
- POSTGRES_USER
- DB_PASSWORD
- DB_URL
- DB_USERNAME
- JWT_SECRET
- JWT_EXPIRATION
- ADMIN_EMAIL
- ADMIN_PASSWORD
- CORS_ALLOWED_ORIGINS
- SHOW_SQL

Use strong credentials and a cryptographically random JWT secret.
Do not commit `.env` to Git.

## Deploy with Docker Compose

Build and start the application and PostgreSQL:

    docker compose up -d --build

Check running containers:

    docker compose ps

View application logs:

    docker compose logs -f app

View database logs:

    docker compose logs -f postgres

## Verify Deployment

Application base URL:

    http://localhost:8080

Swagger UI:

    http://localhost:8080/swagger-ui/index.html

Health endpoint:

    http://localhost:8080/actuator/health

## Stop the Application

Stop containers without deleting persistent database data:

    docker compose down

The PostgreSQL data is stored in the named Docker volume
`postgres_data`.

## Run Without Docker

Start PostgreSQL separately and configure the required environment
variables. Then run:

    ./mvnw spring-boot:run

## Security Notes

- Keep credentials in environment variables.
- Never commit `.env` or production secrets.
- Use HTTPS and managed secrets in production.
- Configure database backups before production deployment.
