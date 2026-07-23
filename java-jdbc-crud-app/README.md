# Bank Account CRUD — JDBC + MySQL

A console CLI that performs Create, Read, Update, and Delete operations on a
`bank_account` table in MySQL using plain JDBC. Every query uses a
`PreparedStatement` (no string-concatenated SQL), and every `Connection`,
`Statement`, and `ResultSet` is opened in a try-with-resources block so it's
always closed, even on error.

## Project layout

```
src/com/skillaudit/jdbccrud/
  DBConnection.java     - opens a JDBC connection using db.properties
  Account.java          - plain data holder for a row
  AccountDAO.java        - all CRUD SQL, via PreparedStatement
  AccountCliApp.java      - console menu (main entry point)
sql/schema.sql          - creates the database and bank_account table
lib/                    - MySQL Connector/J driver jar
db.properties.example   - template for your local DB credentials
```

## Prerequisites

- JDK 17 or newer
- A running MySQL server (tested against MySQL 8.4)

## Setup

1. **Create the database and table.** From a terminal with `mysql` on your
   PATH (or the full path to `mysql.exe`), run:

   ```
   mysql -u root -p < sql\schema.sql
   ```

   This creates a `skillaudit_bank_jdbc` database with one `bank_account`
   table.

2. **Configure your credentials.** Copy the example config and fill in your
   real password:

   ```
   copy db.properties.example db.properties
   ```

   Edit `db.properties`:

   ```
   db.url=jdbc:mysql://localhost:3306/skillaudit_bank_jdbc
   db.user=root
   db.password=your_password_here
   ```

   `db.properties` is gitignored — never commit your real password.

3. **Compile:**

   ```
   javac -encoding UTF-8 -cp lib\mysql-connector-j-9.7.0.jar -d out src\com\skillaudit\jdbccrud\*.java
   ```

4. **Run** (from the project root, so `db.properties` is found; the driver
   jar must stay on the classpath):

   ```
   java -cp "out;lib\mysql-connector-j-9.7.0.jar" com.skillaudit.jdbccrud.AccountCliApp
   ```

## Starting MySQL

If MySQL isn't already running as a service on your machine, start it
manually before running the app:

```
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --defaults-file="C:\ProgramData\MySQL\MySQL Server 8.4\my.ini" --console
```

Leave that window open while you use the app (or run it in the background).

## Menu

```
1. Create account
2. List all accounts
3. Find account by ID
4. Update account
5. Delete account
0. Exit
```
