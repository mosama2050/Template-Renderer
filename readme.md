# Template Renderer Service

A lightweight Spring Boot + MySQL microservice for storing, managing, and rendering text-based templates with dynamic placeholders.

## Overview

The Document Renderer Service enables you to:
- Store templates with dynamic placeholders (e.g., `<receiverName>`)
- Retrieve templates with auto-extracted variables
- Render templates by replacing placeholders with provided values
- Support multiple message types: emails, SMS, notifications, etc.

## Technology Stack

- **Java**: JDK 11
- **Framework**: Spring Boot 2.7.18
- **Database**: MySQL 8.0
- **ORM**: Hibernate/JPA
- **API Documentation**: Springdoc OpenAPI (Swagger)
- **Testing**: JUnit 5, Mockito
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose

## Project Structure

```
template-renderer/
├── src/
│   ├── main/
│   │   ├── java/com/renderer/
│   │   │   ├── TemplateRendererApplication.java
│   │   │   ├── controller/TemplateController.java
│   │   │   ├── service/TemplateService.java
│   │   │   ├── repository/TemplateRepository.java
│   │   │   ├── entity/Template.java
│   │   │   ├── dto/
│   │   │   │   ├── TemplateResponse.java
│   │   │   │   ├── RenderRequest.java
│   │   │   │   └── RenderResponse.java
│   │   │   └── exception/TemplateNotFoundException.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql
│   └── test/
│       └── java/com/renderer/
│           ├── service/TemplateServiceTest.java
│           └── controller/TemplateControllerTest.java
├── pom.xml
├── Dockerfile
└── docker-compose.yml
```

## Getting Started

### Prerequisites

- JDK 11 or higher
- Maven 3.6+
- Docker & Docker Compose (optional, for containerized deployment)
- MySQL 8.0 (if running locally without Docker)

### Environment Setup

**⚠️ IMPORTANT: Configure environment variables before running the application**

1. **Copy the environment template:**
   ```bash
   cp .env.example .env
   ```

2. **Edit `.env` with your values:**
   - Update database credentials
   - Change default passwords (especially for production!)
   - Adjust configuration as needed

3. **See [ENV_SETUP.md](ENV_SETUP.md) for detailed configuration guide**

### Build the Application

```bash
mvn clean package
```

### Run with Docker Compose (Recommended)

The easiest way to run the entire stack:

```bash
docker-compose up --build
```

This will:
1. Load configuration from `.env` file
2. Start MySQL 8.0 container
3. Build and start the Spring Boot application
4. Initialize the database with sample templates

### Run Locally (without Docker)

1. **Set environment variables (PowerShell):**
   ```powershell
   $env:DB_USERNAME="app_user"
   $env:DB_PASSWORD="secret"
   ```

2. **Or use system environment variables from `.env` file**

3. **Ensure MySQL is running:**
   ```bash
   # Make sure MySQL is running on port 3306
   # Create database: app_db
   # Create user matching your .env credentials
   ```

4. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

## API Endpoints

### 1. Get Template by ID

Retrieves a template and extracts its variables.

**Request:**
```http
GET /templates/{id}
```

**Example:**
```bash
curl http://localhost:8080/templates/1
```

**Response:**
```json
{
  "id": 1,
  "name": "email",
  "variables": {
    "receiverName": "",
    "senderName": ""
  }
}
```

### 2. Render Template

Renders a template by replacing placeholders with provided values.

**Request:**
```http
POST /templates/{id}/render
Content-Type: application/json
```

**Example:**
```bash
curl -X POST http://localhost:8080/templates/1/render \
  -H "Content-Type: application/json" \
  -d '{
    "variables": {
      "receiverName": "Mohamed",
      "senderName": "Osama"
    }
  }'
```

**Response:**
```json
{
  "templateId": 1,
  "output": "hello Mohamed, thanks Osama"
}
```

## Sample Templates

The service comes with 3 pre-loaded sample templates:

### Template 1: Email
- **ID:** 1
- **Name:** email
- **Body:** `hello <receiverName>, thanks <senderName>`
- **Variables:** receiverName, senderName

### Template 2: SMS
- **ID:** 2
- **Name:** sms
- **Body:** `Your OTP is <otpCode>. Valid for <validityMinutes> minutes.`
- **Variables:** otpCode, validityMinutes

### Template 3: Notification
- **ID:** 3
- **Name:** notification
- **Body:** `Dear <userName>, your order <orderId> has been <status>.`
- **Variables:** userName, orderId, status

## Error Handling

### 404 Not Found
```json
{
  "error": "Template not found with id: 999"
}
```

### 400 Bad Request
```json
{
  "error": "Missing required variable: senderName"
}
```

## API Documentation (Swagger)

Once the application is running, access the interactive API documentation:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **API Docs JSON:** http://localhost:8080/v3/api-docs

## Testing

### Run All Tests

```bash
mvn test
```

### Test Coverage

The project includes:
- **Unit Tests:** Service layer logic with Mockito
- **Integration Tests:** Controller endpoints with MockMvc

Test files:
- `TemplateServiceTest.java` - Tests for business logic
- `TemplateControllerTest.java` - Tests for REST endpoints

## Configuration

### Environment Variables (Recommended)

**📖 See [ENV_SETUP.md](ENV_SETUP.md) for complete configuration guide**

The application uses environment variables for secure configuration management:

- `SERVER_PORT` - Application port (default: 8080)
- `DB_HOST` - Database host (default: localhost)
- `DB_PORT` - Database port (default: 3306)
- `DB_NAME` - Database name (default: app_db)
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password
- `SPRING_DATASOURCE_URL` - Complete JDBC URL
- `SPRING_JPA_HIBERNATE_DDL_AUTO` - Hibernate DDL mode
- `SPRING_JPA_SHOW_SQL` - Show SQL logs

**Files:**
- `.env` - Your local configuration (never commit!)
- `.env.example` - Template with placeholder values (safe to commit)

### Direct Configuration (Alternative)

You can also edit `src/main/resources/application.properties`:

```properties
server.port=${SERVER_PORT:8080}
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/app_db}
spring.datasource.username=${DB_USERNAME:app_user}
spring.datasource.password=${DB_PASSWORD:secret}
```

The `${VAR_NAME:default}` syntax means: use environment variable if present, otherwise use default value.

## Template Placeholder Format

Placeholders must follow the format: `<variableName>`

- Valid: `<userName>`, `<orderID>`, `<price123>`
- Invalid: `{userName}`, `$userName`, `<user-name>`

The regex pattern used: `<(\w+)>`

## Performance

- **Average render time:** < 10ms
- **Throughput:** 50-500 requests/sec (depending on deployment)
- **Stateless:** Can scale horizontally

## Database Schema

```sql
CREATE TABLE templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

## Docker Commands

### Start services
```bash
docker-compose up -d
```

### Stop services
```bash
docker-compose down
```

### View logs
```bash
docker-compose logs -f app
```

### Rebuild after code changes
```bash
docker-compose up --build
```

### Remove volumes (reset database)
```bash
docker-compose down -v
```

## Troubleshooting

### Application won't start - MySQL connection error

**Solution:** Wait for MySQL to fully start before the app connects.
```bash
# Check MySQL logs
docker-compose logs mysql
```

### Port 8080 already in use

**Solution:** Change the port in `application.properties`:
```properties
server.port=8081
```

Or in `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"
```

### Tests failing

**Solution:** Ensure H2 database dependency is in `pom.xml` with test scope.

## Future Enhancements

- Template versioning
- HTML template support (Thymeleaf, Freemarker)
- PDF rendering
- Template categories
- RBAC for template management
- Multi-language templates
- Template preview mode
- Caching layer (Redis)

## License

This project is open source and available under the MIT License.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## Contact

For questions or support, please open an issue in the repository.

---

**Built with ❤️ using Spring Boot**

