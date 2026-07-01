# Deployment Guide - SFJ Digital Portal

## Production Deployment Checklist

### Pre-Deployment

- [ ] Update database credentials for production
- [ ] Configure production application URLs
- [ ] Set proper logging levels (INFO/WARN)
- [ ] Enable Thymeleaf cache
- [ ] Disable SQL logging
- [ ] Configure HTTPS/SSL
- [ ] Set up database backups
- [ ] Configure firewall rules
- [ ] Update default HR password
- [ ] Review security headers
- [ ] Test all application integrations

### Environment Variables

Create environment-specific configuration:

**Production (`application-prod.properties`):**

```properties
# Database
spring.datasource.url=jdbc:mysql://prod-db-server:3306/sfj_digital_portal?useSSL=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# Thymeleaf
spring.thymeleaf.cache=true

# JPA
spring.jpa.show-sql=false
spring.jpa.hibernate.ddl-auto=validate

# Logging
logging.level.org.springframework.security=WARN
logging.level.com.sfj.digitalportal=INFO
logging.level.org.hibernate.SQL=WARN

# Server
server.port=8080
server.servlet.context-path=/

# Session
server.servlet.session.timeout=30m

# Application URLs
applications.mn-id-card.url=https://mn-id-card.sfj.com
applications.id-card.url=https://id-card.sfj.com
applications.visiting-card.url=https://visiting-card.sfj.com
applications.mn-signature-card.url=https://mn-signature-card.sfj.com
```

### Database Setup

1. Create production database:

```sql
CREATE DATABASE sfj_digital_portal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Create database user with restricted privileges:

```sql
CREATE USER 'sfj_portal'@'%' IDENTIFIED BY 'strong_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON sfj_digital_portal.* TO 'sfj_portal'@'%';
FLUSH PRIVILEGES;
```

3. Run schema migration (if using Flyway/Liquibase in future)

### SSL/TLS Configuration

**Option 1: Self-Signed Certificate (Development)**

```bash
keytool -genkeypair -alias sfj-portal -keyalg RSA -keysize 2048 -storetype PKCS12 -keystore keystore.p12 -validity 365
```

Add to `application.properties`:

```properties
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=your_password
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=sfj-portal
```

**Option 2: Let's Encrypt (Production)**

Use Certbot to generate and renew certificates automatically.

### Reverse Proxy Configuration

**Nginx Configuration:**

```nginx
server {
    listen 80;
    server_name portal.sfj.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name portal.sfj.com;

    ssl_certificate /etc/letsencrypt/live/portal.sfj.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/portal.sfj.com/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

**Apache Configuration:**

```apache
<VirtualHost *:80>
    ServerName portal.sfj.com
    Redirect permanent / https://portal.sfj.com/
</VirtualHost>

<VirtualHost *:443>
    ServerName portal.sfj.com
    SSLEngine on
    SSLCertificateFile /etc/letsencrypt/live/portal.sfj.com/fullchain.pem
    SSLCertificateKeyFile /etc/letsencrypt/live/portal.sfj.com/privkey.pem

    ProxyPreserveHost On
    ProxyPass / http://localhost:8080/
    ProxyPassReverse / http://localhost:8080/
</VirtualHost>
```

### Systemd Service

Create `/etc/systemd/system/sfj-digital-portal.service`:

```ini
[Unit]
Description=SFJ Digital Portal
After=network.target mysql.service

[Service]
Type=simple
User=sfj
Group=sfj
WorkingDirectory=/opt/sfj-digital-portal
ExecStart=/usr/bin/java -jar /opt/sfj-digital-portal/digitalportal-0.0.1-SNAPSHOT.jar
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=sfj-portal

[Install]
WantedBy=multi-user.target
```

Enable and start:

```bash
sudo systemctl daemon-reload
sudo systemctl enable sfj-digital-portal
sudo systemctl start sfj-digital-portal
sudo systemctl status sfj-digital-portal
```

### Docker Deployment

**Docker Compose (`docker-compose.yml`):**

```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/sfj_digital_portal
      - SPRING_DATASOURCE_USERNAME=sfj_portal
      - SPRING_DATASOURCE_PASSWORD=${DB_PASSWORD}
    depends_on:
      - db
    restart: unless-stopped

  db:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=${MYSQL_ROOT_PASSWORD}
      - MYSQL_DATABASE=sfj_digital_portal
      - MYSQL_USER=sfj_portal
      - MYSQL_PASSWORD=${DB_PASSWORD}
    volumes:
      - mysql_data:/var/lib/mysql
    restart: unless-stopped

volumes:
  mysql_data:
```

Deploy:

```bash
docker-compose up -d
```

### Monitoring

**Application Monitoring:**

- Enable Spring Boot Actuator (add to `pom.xml` if needed)
- Configure health checks
- Set up log aggregation (ELK, Splunk, etc.)
- Monitor JVM metrics

**Database Monitoring:**

- Monitor connection pool usage
- Track query performance
- Set up slow query logging
- Monitor disk space

### Backup Strategy

**Database Backups:**

```bash
# Daily backup
mysqldump -u sfj_portal -p sfj_digital_portal > backup_$(date +%Y%m%d).sql

# Automated backup script
0 2 * * * /usr/bin/mysqldump -u sfj_portal -p'password' sfj_digital_portal | gzip > /backups/sfj_portal_$(date +\%Y\%m\%d).sql.gz
```

**Application Backups:**

- Backup JAR file
- Backup configuration files
- Backup static assets

### Security Hardening

- [ ] Change default HR password
- [ ] Enable HTTPS only
- [ ] Configure firewall (allow only necessary ports)
- [ ] Set up intrusion detection
- [ ] Regular security updates
- [ ] Implement rate limiting
- [ ] Set up audit logging
- [ ] Regular penetration testing

### Performance Tuning

**JVM Options:**

```bash
java -Xms512m -Xmx1024m -XX:+UseG1GC -jar digitalportal-0.0.1-SNAPSHOT.jar
```

**Database Connection Pool:**

```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

### Rollback Procedure

1. Stop current service
2. Restore previous JAR file
3. Restore database backup (if needed)
4. Restart service
5. Verify functionality

### Post-Deployment

- [ ] Verify login functionality
- [ ] Test all application links
- [ ] Check error logs
- [ ] Monitor performance
- [ ] Verify session timeout
- [ ] Test logout functionality
- [ ] Check security headers
- [ ] Verify responsive design

### Contact Information

**Development Team:** dev-team@sfj.com  
**Operations Team:** ops-team@sfj.com  
**Emergency Contact:** emergency@sfj.com
