# FinFlow — Microservices Loan Application Platform

## Architecture
| Service | Port | Description |
|---|---|---|
| eureka-server | 8761 | Service discovery |
| gateway-service | 8080 | API Gateway + JWT validation |
| auth-service | 8081 | Registration, login, user management |
| application-service | 8082 | Loan application lifecycle |
| document-service | 8083 | KYC document upload & verification |
| admin-service | 8084 | Admin decisions, EMI calc, reports |

## Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0 (password: `12345`)
- RabbitMQ (for document events — optional for basic testing)

## Quick Start (Local)

### 1. Start infrastructure
```bash
# MySQL on port 3306, root password = 12345
# RabbitMQ on port 5672 (optional)
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=12345 mysql:8.0
docker run -d -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

### 2. Build all services
```bash
cd auth-service      && mvn clean package -DskipTests && cd ..
cd application-service && mvn clean package -DskipTests && cd ..
cd document-service  && mvn clean package -DskipTests && cd ..
cd admin-service     && mvn clean package -DskipTests && cd ..
cd gateway-service   && mvn clean package -DskipTests && cd ..
cd eureka-server     && mvn clean package -DskipTests && cd ..
```

### 3. Start in order
```bash
java -jar eureka-server/target/eureka-server-1.0.0.jar &
sleep 10
java -jar auth-service/target/auth-service-1.0.0.jar &
java -jar application-service/target/application-service-1.0.0.jar &
java -jar document-service/target/document-service-1.0.0.jar &
java -jar admin-service/target/admin-service-1.0.0.jar &
sleep 10
java -jar gateway-service/target/gateway-service-1.0.0.jar &
```

## Docker Compose (Recommended)
```bash
# Build all jars first
for svc in auth-service application-service document-service admin-service gateway-service eureka-server; do
  cd $svc && mvn clean package -DskipTests && cd ..
done

docker-compose up --build
```

## API Test Flow

### 1. Sign Up
```
POST http://localhost:8080/gateway/auth/signup
{
  "firstName": "John", "lastName": "Doe",
  "email": "john@finflow.com", "password": "password123",
  "phone": "9876543210", "role": "APPLICANT"
}
```

### 2. Login
```
POST http://localhost:8080/gateway/auth/login
{ "email": "john@finflow.com", "password": "password123" }
→ Copy the token from response
```

### 3. Create Loan Application
```
POST http://localhost:8080/gateway/applications
Authorization: Bearer <TOKEN>
{
  "firstName": "John", "lastName": "Doe",
  "phone": "9876543210", "dateOfBirth": "1995-05-15",
  "address": "123 Main Street", "city": "Ludhiana",
  "state": "Punjab", "pincode": "141001",
  "employmentType": "SALARIED", "loanAmount": 500000,
  "tenureMonths": 60, "loanType": "PERSONAL"
}
```

### 4. Create Admin User
```
POST http://localhost:8080/gateway/auth/signup
{ ..., "role": "ADMIN" }
```

## Swagger UIs (direct service access)
- Auth: http://localhost:8081/swagger-ui.html
- Application: http://localhost:8082/swagger-ui.html
- Document: http://localhost:8083/swagger-ui.html
- Admin: http://localhost:8084/swagger-ui.html

## Bugs Fixed
1. **Critical — 403 Forbidden**: Double Base64 JWT key encoding in all JwtUtil classes
2. **CORS preflight 403**: Gateway was not passing OPTIONS requests through
3. **Validate endpoint blocked**: `/gateway/auth/validate` missing from open paths
4. **Admin Swagger blocked**: SecurityConfig blocked all requests including Swagger
5. **Silent 403 no message**: Added `authenticationEntryPoint` returning proper 401
6. **CORS exposed-headers**: Added `Authorization` to exposed CORS headers + PATCH method
7. **Docker MySQL password mismatch**: Compose used `root` but services configured `12345`
8. **WebClient not load-balanced**: Added `@LoadBalanced` for Eureka service-name resolution
9. **Wrong HTTP status codes**: RuntimeExceptions all mapped to 400; now return 403/404/409 correctly
10. **Deprecated Docker image**: Switched from `openjdk:17-jdk-slim` to `eclipse-temurin:17-jre-alpine`
