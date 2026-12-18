# MySQL Storage Forecast CLI

A Java CLI that reads the current MySQL storage size (table data + indexes), applies a user-defined monthly growth percentage, and prints a 12-month forecast. The report can optionally be saved as `forecast.txt`.

## Features
- Connects to MySQL using JDBC.
- Retrieves `SUM(data_length + index_length)` from `information_schema.tables`.
- Accepts the monthly growth percentage as a command-line argument.
- Prints month-by-month projected sizes in MB and GB.
- Optional `--output` argument writes the report to `forecast.txt`.
- Unit tests cover the forecast calculation.

## Requirements
- Java 17+
- Maven 3.8+
- MySQL 8.x or compatible

## 1. Prepare MySQL

Create a database and a user. Example:

```sql
CREATE DATABASE company_db;
CREATE USER 'forecast_user'@'localhost' IDENTIFIED BY 'change_this_password';
GRANT SELECT ON company_db.* TO 'forecast_user'@'localhost';
GRANT SELECT ON information_schema.* TO 'forecast_user'@'localhost';
FLUSH PRIVILEGES;
```

The selected database may be empty; its reported size will be 0 MB.

## 2. Configure environment variables

Required: `MYSQL_DATABASE`, `MYSQL_USER`. Optional: `MYSQL_HOST` (default `localhost`), `MYSQL_PORT` (default `3306`), `MYSQL_PASSWORD` (default empty).

Windows PowerShell:
```powershell
$env:MYSQL_HOST="localhost"
$env:MYSQL_PORT="3306"
$env:MYSQL_DATABASE="company_db"
$env:MYSQL_USER="forecast_user"
$env:MYSQL_PASSWORD="change_this_password"
```

macOS/Linux:
```bash
export MYSQL_HOST=localhost
export MYSQL_PORT=3306
export MYSQL_DATABASE=company_db
export MYSQL_USER=forecast_user
export MYSQL_PASSWORD='change_this_password'
```

## 3. Build and run

From the project directory:

```bash
mvn clean test package
java -jar target/mysql-storage-forecast-1.0.0.jar 5
```

Save the report as well:
```bash
java -jar target/mysql-storage-forecast-1.0.0.jar 5 --output
```

`5` means 5% monthly growth. The calculation compounds monthly:
`next month size = previous month size * (1 + growth percentage / 100)`.

## Example output

```text
MYSQL STORAGE FORECAST
Database       : company_db
Current size   : 120.00 MB
Monthly growth : 5.00%

Month      | Size (MB)          | Size (GB)
-----------+--------------------+--------------------
1          | 126.00             | 0.12
2          | 132.30             | 0.13
...
12         | 215.51             | 0.21
```

Values are illustrative; actual output depends on the connected database.

## Project structure

```text
mysql-storage-forecast/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/java/com/storageforecast/
    │   ├── Main.java
    │   ├── DatabaseConfig.java
    │   ├── MySqlStorageRepository.java
    │   ├── ForecastRow.java
    │   ├── ForecastService.java
    │   └── ForecastFormatter.java
    └── test/java/com/storageforecast/
        └── ForecastServiceTest.java
```

## Notes
- MySQL table-size values are metadata estimates and may differ from physical disk usage.
- The application only reads database metadata; it does not modify records.
- Do not commit database passwords to GitHub. Use environment variables.
