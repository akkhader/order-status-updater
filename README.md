# Order Status Updater

A Maven Java project that reads Order IDs from an Excel file and updates each order's status to `delivered` by calling the change-order-status API.

---

## Project Structure

```
order-status-updater/
├── pom.xml
├── README.md
├── orders.xlsx                          ← Place your Excel file here
└── src/
    └── main/
        ├── java/com/orders/updater/
        │   ├── Main.java                ← Entry point
        │   ├── AppConfig.java           ← Configuration
        │   ├── ExcelReader.java         ← Reads order IDs from Excel
        │   ├── OrderStatusClient.java   ← HTTP API client
        │   ├── OrderProcessor.java      ← Orchestrator
        │   ├── ProcessingResult.java    ← Result aggregator
        │   └── ApiResponse.java        ← Per-order response model
        └── resources/
            ├── application.properties  ← Config file
            └── logback.xml             ← Logging config
```

---

## Excel File Format

Place your `orders.xlsx` next to the JAR (or set `EXCEL_FILE_PATH`).

| Order ID  | Customer | Amount |
|-----------|----------|--------|
| ORD-001   | Alice    | 100    |
| ORD-002   | Bob      | 200    |

- **Row 0** = header (skipped by default)
- **Column 0** = Order ID (configurable)

---

## Configuration

Edit `src/main/resources/application.properties` **or** set environment variables:

| Property                      | Env Variable       | Default              | Description                        |
|-------------------------------|--------------------|----------------------|------------------------------------|
| `api.base.url`                | `API_BASE_URL`     | `https://api-ss-...` | Base URL of the API                |
| `api.manager.token`           | `MANAGER_TOKEN`    | –                    | X-MANAGER-TOKEN header             |
| `api.bearer.token`            | `BEARER_TOKEN`     | –                    | Authorization Bearer token         |
| `order.status`                | –                  | `delivered`          | Target order status                |
| `excel.file.path`             | `EXCEL_FILE_PATH`  | `orders.xlsx`        | Path to Excel file                 |
| `excel.order.id.column`       | –                  | `0`                  | 0-based column index for Order ID  |
| `excel.start.row`             | –                  | `1`                  | 0-based row index to start reading |
| `processing.delay.ms`         | –                  | `200`                | Delay (ms) between API calls       |
| `processing.max.retries`      | –                  | `3`                  | Retries on 5xx errors              |

---

## Build & Run

### Prerequisites
- Java 11+
- Maven 3.6+

### Build
```bash
mvn clean package -DskipTests
```

### Run
```bash
# Using environment variables for sensitive config
export BEARER_TOKEN="lyZF9vcmRlcn..."
export MANAGER_TOKEN="your-manager-token"
export EXCEL_FILE_PATH="/path/to/orders.xlsx"

java -jar target/order-status-updater-1.0.0.jar
```

### Run Tests
```bash
mvn test
```

---

## Output

- Logs printed to console + `logs/order-updater.log`
- Exit code `0` = all succeeded, `1` = some failed, `2` = fatal error

### Sample log output
```
2024-01-15 10:30:01 [INFO ] OrderProcessor - Starting to process 3 order(s)
2024-01-15 10:30:01 [INFO ] OrderProcessor - [1/3] Processing orderId: ORD-001
2024-01-15 10:30:01 [INFO ] OrderProcessor - [1/3] ✓ SUCCESS – orderId: ORD-001 (HTTP 200)
2024-01-15 10:30:01 [INFO ] OrderProcessor - [2/3] Processing orderId: ORD-002
2024-01-15 10:30:02 [INFO ] OrderProcessor - [2/3] ✓ SUCCESS – orderId: ORD-002 (HTTP 200)
...
  PROCESSING SUMMARY
  Total processed : 3
  Successful       : 3
  Failed           : 0
```
