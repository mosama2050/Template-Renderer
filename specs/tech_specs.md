1. Technology Stack

Backend: Spring Boot (compatible with JDK 11)

Java Version: JDK 11

Database: MySQL 8.x

Containerization: Docker & Docker Compose

ORM: Hibernate / JPA

Build Tool: Maven

Logging: Logback (Spring Boot default)

API Documentation: Swagger / Springdoc OpenAPI

Testing: JUnit 5, Mockito

2. Architecture Overview

Spring Boot Layered Architecture

Controller Layer → REST endpoints

Service Layer → Business logic

Repository Layer → Data access via JPA

Domain Layer → Entities, DTOs

Configuration Management

application.properties

Profiles: dev, prod

Security (optional)

Spring Security (JWT or Basic Auth as needed)

3. Database Specification

Engine: MySQL 8+

Charset: utf8mb4

Collation: utf8mb4_unicode_ci

Connection Pool: HikariCP (default in Spring Boot)

Schema Migration (optional): Flyway / Liquibase

Database Environment Variables
DB_HOST=mysql
DB_PORT=3306
DB_NAME=app_db
DB_USER=app_user
DB_PASSWORD=secret

4. Docker Compose Setup
docker-compose.yml
version: "3.9"

services:
  mysql:
    image: mysql:8.0
    container_name: app_mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: secret
      MYSQL_DATABASE: app_db
      MYSQL_USER: app_user
      MYSQL_PASSWORD: secret
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  app:
    build: .
    container_name: springboot_app
    restart: always
    depends_on:
      - mysql
    environment:
      SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/app_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME=app_user
      SPRING_DATASOURCE_PASSWORD=secret
    ports:
      - "8080:8080"

volumes:
  mysql_data:

5. Application Configuration
application.properties
# ======================
# Server
# ======================
server.port=8080

# ======================
# Datasource
# ======================
spring.datasource.url=jdbc:mysql://localhost:3306/app_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=app_user
spring.datasource.password=secret

# ======================
# JPA / Hibernate
# ======================
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# ======================
# Springdoc OpenAPI / Swagger
# ======================
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/v3/api-docs

6. Dockerfile
FROM openjdk:11-jdk
WORKDIR /app
COPY target/app.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]

7. Build & Run Instructions
Build JAR
mvn clean package -DskipTests

Run with Docker Compose
docker-compose up --build

8. API Documentation

Once the container is running:

Swagger UI:

http://localhost:8080/swagger-ui.html

9. Additional Notes

Use .env to override credentials in production.

Use multi-stage Docker builds to reduce image size.

Ensure MySQL container has enough memory (512MB+ recommended).

Prefer environment variables instead of hardcoded configs.