# Environment Variables Setup Guide

This project uses environment variables to manage sensitive configuration data securely.

## Quick Start

1. **Copy the example file:**
   ```bash
   cp .env.example .env
   ```

2. **Edit the `.env` file with your actual values:**
   - Update database credentials
   - Change default passwords (especially for production!)
   - Adjust configuration as needed

3. **Never commit the `.env` file:**
   - The `.env` file is already in `.gitignore`
   - Only commit `.env.example` with placeholder values

## Files Overview

### `.env.example`
- Template file with placeholder values
- Safe to commit to version control
- Used as a reference for required environment variables
- Developers should copy this to create their local `.env` file

### `.env`
- Contains actual sensitive values
- **NEVER commit this file to version control**
- Each developer/environment should have their own `.env` file
- Already added to `.gitignore` for safety

## Environment Variables

### Server Configuration
- `SERVER_PORT`: Port number for the Spring Boot application (default: 8080)

### Database Configuration
- `DB_HOST`: MySQL database host (default: localhost)
- `DB_PORT`: MySQL database port (default: 3306)
- `DB_NAME`: Database name (default: app_db)
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `MYSQL_ROOT_PASSWORD`: MySQL root password (for Docker setup)

### Spring Configuration
- `SPRING_DATASOURCE_URL`: Complete JDBC connection string
- `SPRING_JPA_HIBERNATE_DDL_AUTO`: Hibernate DDL auto mode (update, create, create-drop, validate)
- `SPRING_JPA_SHOW_SQL`: Show SQL queries in logs (true/false)
- `SPRING_PROFILES_ACTIVE`: Active Spring profile (dev, prod, test)

## How It Works

### Spring Boot Application
The `application.properties` file uses Spring's property placeholder syntax:
```properties
spring.datasource.username=${DB_USERNAME:app_user}
```

This means:
- Try to read `DB_USERNAME` from environment variables
- If not found, use `app_user` as the default value

### Docker Compose
The `docker-compose.yml` file automatically loads variables from `.env`:
```yaml
env_file:
  - .env
environment:
  MYSQL_PASSWORD: ${DB_PASSWORD}
```

## Running the Application

### Local Development (without Docker)
Spring Boot will automatically read system environment variables. You can set them:

**PowerShell (Windows):**
```powershell
$env:DB_USERNAME="app_user"
$env:DB_PASSWORD="your_password"
mvn spring-boot:run
```

**Bash (Linux/Mac):**
```bash
export DB_USERNAME=app_user
export DB_PASSWORD=your_password
mvn spring-boot:run
```

Or use a `.env` file loader like `dotenv-maven-plugin` (requires additional setup).

### Docker Compose
Docker Compose automatically reads the `.env` file:
```bash
docker-compose up
```

## Security Best Practices

1. **Never commit sensitive data**
   - Keep `.env` in `.gitignore` ✅
   - Only commit `.env.example` with placeholders ✅
   - Rotate credentials regularly

2. **Use strong passwords**
   - Change default passwords (especially `secret`!)
   - Use different passwords for different environments
   - Consider using password managers

3. **Different configs per environment**
   - Development: Use `.env` with dev credentials
   - Production: Use environment variables or secret management services
   - CI/CD: Use encrypted secrets in your pipeline

4. **Production deployments**
   - Use proper secret management (AWS Secrets Manager, Azure Key Vault, HashiCorp Vault)
   - Set environment variables directly in your hosting platform
   - Never use `.env` files in production containers

## Troubleshooting

### Application can't connect to database
- Verify `.env` file exists and has correct values
- Check if MySQL is running (`docker-compose ps`)
- Verify database credentials are correct

### Docker Compose can't find variables
- Ensure `.env` file is in the same directory as `docker-compose.yml`
- Check variable names match exactly (case-sensitive)
- Restart Docker Compose after changing `.env`

### Variables not being read
- Verify `.env` file format (no quotes needed for values)
- Check for typos in variable names
- Ensure no spaces around `=` sign

## Additional Resources

- [Spring Boot Externalized Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Docker Compose Environment Variables](https://docs.docker.com/compose/environment-variables/)
- [The Twelve-Factor App: Config](https://12factor.net/config)

