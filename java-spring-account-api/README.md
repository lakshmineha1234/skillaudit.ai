# Bank Account API — Spring Boot REST API

A 5-endpoint CRUD REST API for bank accounts, built with Spring Boot, Spring
Data JPA, and MySQL.

## Endpoints

| Method | Path                | Description         | Success | Not found |
|--------|---------------------|----------------------|---------|-----------|
| POST   | `/api/accounts`     | Create an account   | 201     | -         |
| GET    | `/api/accounts`     | List all accounts   | 200     | -         |
| GET    | `/api/accounts/{id}`| Get one account     | 200     | 404       |
| PUT    | `/api/accounts/{id}`| Update an account   | 200     | 404       |
| DELETE | `/api/accounts/{id}`| Delete an account   | 204     | 404       |

Request/response body shape:

```json
{
  "id": 1,
  "accountHolderName": "Asha Menon",
  "accountType": "SAVINGS",
  "balance": 15000.00
}
```

## Project layout

```
src/main/java/com/skillaudit/accountapi/
  AccountApiApplication.java     - Spring Boot entry point
  model/Account.java             - JPA entity
  repository/AccountRepository.java - Spring Data JPA repository
  controller/AccountController.java - @RestController with the 5 endpoints
  config/WebConfig.java          - CORS configuration
src/main/resources/
  application.properties.example - template for local DB config
postman/Account-API.postman_collection.json - importable Postman collection
```

## Prerequisites

- JDK 21 or newer
- A running MySQL server (tested against MySQL 8.4)
- No local Maven install needed — this project includes the Maven wrapper
  (`mvnw` / `mvnw.cmd`), which downloads what it needs on first run.

## Setup

1. **Create the database:**

   ```
   mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS skillaudit_bank_api;"
   ```

2. **Configure your credentials.** Copy the example config and fill in your
   real password:

   ```
   copy src\main\resources\application.properties.example src\main\resources\application.properties
   ```

   Edit `application.properties`:

   ```
   spring.datasource.url=jdbc:mysql://localhost:3306/skillaudit_bank_api
   spring.datasource.username=root
   spring.datasource.password=your_password_here
   ```

   `application.properties` is gitignored — never commit your real password.
   `spring.jpa.hibernate.ddl-auto=update` means Hibernate creates/updates the
   `account` table automatically on startup; no manual schema script needed.

3. **Run:**

   ```
   mvnw.cmd spring-boot:run
   ```

   The API starts on `http://localhost:8080`.

## Testing the endpoints

**Postman:** import `postman/Account-API.postman_collection.json` and run
each request in order (Create, Get All, Get By Id, Update, Delete).

**curl:**

```
curl -X POST http://localhost:8080/api/accounts -H "Content-Type: application/json" -d "{\"accountHolderName\":\"Asha Menon\",\"accountType\":\"SAVINGS\",\"balance\":15000.00}"
curl http://localhost:8080/api/accounts
curl http://localhost:8080/api/accounts/1
curl -X PUT http://localhost:8080/api/accounts/1 -H "Content-Type: application/json" -d "{\"accountHolderName\":\"Asha R. Menon\",\"accountType\":\"SAVINGS\",\"balance\":17500.00}"
curl -X DELETE http://localhost:8080/api/accounts/1
```

## Starting MySQL

If MySQL isn't already running as a service on your machine, start it
manually before running the app:

```
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --defaults-file="C:\ProgramData\MySQL\MySQL Server 8.4\my.ini" --console
```

Leave that window open while you use the app (or run it in the background).
