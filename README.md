# Bank-Management
 
A bank management project written in Java, with a web interface and an Oracle database.
This is a student project, not affiliated with any real bank.
 
## Features
 
- Sign up and log in
- Deposit, withdraw and transfer money
- View account balances
- Console version to manage clients and accounts
 
## Technologies
 
Java 17+, Oracle Database, JDBC, HTML, CSS, JavaScript
 
## Setup
 
1. Create an Oracle user (as `system`):
 
   ```sql
   CREATE USER bank IDENTIFIED BY your_password;
   GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, UNLIMITED TABLESPACE TO bank;
   ```
 
2. Connect as `bank` and run `database.sql`.
3. Add `ojdbc17.jar` to the project build path.
4. Set the environment variable `DB_PASSWORD` to your password.
5. If needed, change the database URL in `src/database/DBConnection.java`.
 
## Run
 
- **Website:** run `ui.WebServer` from the project folder, then open http://localhost:8080
- **Console:** run `ui.Main`
 