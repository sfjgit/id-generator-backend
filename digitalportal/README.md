# SFJ Digital Portal

A centralized enterprise web portal providing secure single sign-on access to SFJ internal applications.

## Overview

SFJ Digital Portal serves as the single entry point for HR personnel to access all SFJ card-generation applications:
- SFJ MN ID Card Generator
- SFJ ID Card Generator
- SFJ Visiting Card Generator
- SFJ MN Signature Card Generator

## Technology Stack

- **Backend**: Spring Boot 4.1.0, Spring Security, Spring Data JPA
- **Frontend**: Thymeleaf, HTML5, CSS3, Vanilla JavaScript
- **Database**: MySQL
- **Build Tool**: Maven
- **Java Version**: 17

## Features

- Secure authentication with BCrypt password encryption
- Session management with 30-minute timeout
- Professional enterprise dashboard UI
- Access to four integrated applications
- Account lockout after 5 failed login attempts
- Responsive design for all devices
- CSRF protection
- Secure HTTP headers
- Input validation and sanitization

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Git

## Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd digitalportal
```

### 2. Configure Database

Update `src/main/resources/application.properties` with your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sfj_digital_portal?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### 3. Configure Application URLs

Update the external application URLs in `application.properties`:

```properties
applications.mn-id-card.url=http://localhost:8081
applications.id-card.url=http://localhost:8082
applications.visiting-card.url=http://localhost:8083
applications.mn-signature-card.url=http://localhost:8084
```

### 4. Build the Project

```bash
./mvnw clean install
```

Or using Maven directly:

```bash
mvn clean install
```

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

Or using Maven directly:

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Default Credentials

On first startup, a default HR user is created automatically:

- **Username**: `hradmin`
- **Password**: `hradmin@SFJ2024`

**Important**: Change this password immediately after first login.

## Project Structure

```
digitalportal/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/sfj/digitalportal/
│   │   │       ├── config/          # Configuration classes
│   │   │       ├── controller/      # Web controllers
│   │   │       ├── dto/             # Data transfer objects
│   │   │       ├── entity/          # JPA entities
│   │   │       ├── exception/       # Exception handling
│   │   │       ├── repository/      # Data repositories
│   │   │       ├── security/        # Security configuration
│   │   │       ├── service/         # Business logic
│   │   │       └── util/            # Utility classes
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/            # Stylesheets
│   │       │   ├── js/             # JavaScript files
│   │       │   ├── images/         # Image assets
│   │       │   └── fonts/          # Font files
│   │       ├── templates/           # Thymeleaf templates
│   │       │   ├── fragments/      # Reusable fragments
│   │       │   ├── login.html
│   │       │   ├── dashboard.html
│   │       │   ├── access-denied.html
│   │       │   └── error.html
│   │       └── application.properties
│   └── test/
│       └── java/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Security Features

- **Password Encryption**: BCrypt with strength 12
- **Session Management**: 30-minute timeout, single session per user
- **CSRF Protection**: Enabled for all forms
- **Secure Headers**: CSP, X-XSS-Protection, HSTS
- **Account Lockout**: After 5 failed login attempts
- **Input Validation**: Username, email, and role validation
- **SQL Injection Prevention**: Input sanitization

## Configuration

### Database Configuration

The application uses Hibernate with automatic schema updates. Configure in `application.properties`:

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### Security Configuration

Security settings in `application.properties`:

```properties
server.servlet.session.timeout=30m
spring.security.csrf.enabled=true
```

### Logging

Configure logging levels in `application.properties`:

```properties
logging.level.org.springframework.security=DEBUG
logging.level.com.sfj.digitalportal=DEBUG
```

For production, set to INFO or WARN:

```properties
logging.level.org.springframework.security=WARN
logging.level.com.sfj.digitalportal=INFO
```

## Deployment

### Production Configuration

1. Update `application.properties` for production:
   - Set `spring.thymeleaf.cache=true`
   - Set `spring.jpa.show-sql=false`
   - Configure production database URL
   - Update logging levels

2. Build the JAR file:

```bash
./mvnw clean package -DskipTests
```

3. Run the JAR file:

```bash
java -jar target/digitalportal-0.0.1-SNAPSHOT.jar
```

### Docker Deployment

Create a `Dockerfile`:

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/digitalportal-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t sfj-digital-portal .
docker run -p 8080:8080 sfj-digital-portal
```

## API Endpoints

- `GET /login` - Login page
- `POST /login` - Login form submission
- `GET /dashboard` - Dashboard (authenticated)
- `GET /applications/{id}` - Open external application (authenticated)
- `POST /logout` - Logout
- `GET /access-denied` - Access denied page

## User Roles

### HR (Current Version)
- Login to the portal
- Access dashboard
- Open any integrated application
- Logout

### Future Roles (Not Implemented)
- Admin
- Manager
- Employee

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Troubleshooting

### Database Connection Issues

Ensure MySQL is running and credentials are correct in `application.properties`.

### Port Already in Use

Change the server port in `application.properties`:

```properties
server.port=8081
```

### Session Timeout Issues

Adjust session timeout in `application.properties`:

```properties
server.servlet.session.timeout=60m
```

## Development

### Running Tests

```bash
./mvnw test
```

### Code Style

Follow Java naming conventions and Spring Boot best practices.

### Adding New Applications

1. Add configuration in `ApplicationConfig.java`
2. Add URL mapping in `ApplicationController.java`
3. Add card in `dashboard.html`
4. Update `application.properties`

## Support

For issues and questions, contact the development team.

## License

Copyright © 2024 SFJ. All rights reserved.

## Version History

- **v1.0** (June 2024) - Initial release with HR portal and four integrated applications
