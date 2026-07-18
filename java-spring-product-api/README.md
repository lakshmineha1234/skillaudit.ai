# Product API — Spring Boot REST API

A 5-endpoint CRUD REST API for products, built with Spring Boot, Spring Data
JPA, and MySQL.

## Endpoints

| Method | Path                | Description         | Success | Not found |
|--------|---------------------|----------------------|---------|-----------|
| POST   | `/api/products`     | Create a product    | 201     | -         |
| GET    | `/api/products`     | List all products   | 200     | -         |
| GET    | `/api/products/{id}`| Get one product     | 200     | 404       |
| PUT    | `/api/products/{id}`| Update a product    | 200     | 404       |
| DELETE | `/api/products/{id}`| Delete a product    | 204     | 404       |

Request/response body shape:

```json
{
  "id": 1,
  "name": "Wireless Mouse",
  "price": 19.99,
  "quantity": 100
}
```

## Project layout

```
src/main/java/com/skillaudit/productapi/
  ProductApiApplication.java     - Spring Boot entry point
  model/Product.java             - JPA entity
  repository/ProductRepository.java - Spring Data JPA repository
  controller/ProductController.java - @RestController with the 5 endpoints
src/main/resources/
  application.properties.example - template for local DB config
postman/Product-API.postman_collection.json - importable Postman collection
```

## Prerequisites

- JDK 21 or newer
- A running MySQL server (tested against MySQL 8.4)
- No local Maven install needed — this project includes the Maven wrapper
  (`mvnw` / `mvnw.cmd`), which downloads what it needs on first run.

## Setup

1. **Create the database:**

   ```
   mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS skillaudit_products;"
   ```

2. **Configure your credentials.** Copy the example config and fill in your
   real password:

   ```
   copy src\main\resources\application.properties.example src\main\resources\application.properties
   ```

   Edit `application.properties`:

   ```
   spring.datasource.url=jdbc:mysql://localhost:3306/skillaudit_products
   spring.datasource.username=root
   spring.datasource.password=your_password_here
   ```

   `application.properties` is gitignored — never commit your real password.
   `spring.jpa.hibernate.ddl-auto=update` means Hibernate creates/updates the
   `product` table automatically on startup; no manual schema script needed.

3. **Run:**

   ```
   mvnw.cmd spring-boot:run
   ```

   The API starts on `http://localhost:8080`.

## Testing the endpoints

**Postman:** import `postman/Product-API.postman_collection.json` and run
each request in order (Create, Get All, Get By Id, Update, Delete).

**curl:**

```
curl -X POST http://localhost:8080/api/products -H "Content-Type: application/json" -d "{\"name\":\"Wireless Mouse\",\"price\":19.99,\"quantity\":100}"
curl http://localhost:8080/api/products
curl http://localhost:8080/api/products/1
curl -X PUT http://localhost:8080/api/products/1 -H "Content-Type: application/json" -d "{\"name\":\"Wireless Mouse Pro\",\"price\":24.99,\"quantity\":80}"
curl -X DELETE http://localhost:8080/api/products/1
```

## Starting MySQL

If MySQL isn't already running as a service on your machine, start it
manually before running the app:

```
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --defaults-file="C:\ProgramData\MySQL\MySQL Server 8.4\my.ini" --console
```

Leave that window open while you use the app (or run it in the background).
