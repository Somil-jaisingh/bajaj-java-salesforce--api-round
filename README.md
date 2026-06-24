# BFHL API – Chitkara Qualifier (Java / Spring Boot)

## Endpoint
```
POST /bfhl
Content-Type: application/json
```

## Quick Start (local)

```bash
# 1. Update your details in application.properties
# 2. Build and run
mvn spring-boot:run
# API is live at http://localhost:8080/bfhl
```

## Run Tests
```bash
mvn test
```

## Project Structure
```
src/
├── main/java/com/chitkara/bfhl/
│   ├── BfhlApiApplication.java          # Entry point
│   ├── controller/
│   │   └── BfhlController.java          # POST /bfhl
│   ├── service/
│   │   ├── BfhlService.java             # Interface
│   │   └── BfhlServiceImpl.java         # Implementation
│   ├── dto/
│   │   ├── BfhlRequest.java             # Request DTO
│   │   ├── BfhlResponse.java            # Response DTO
│   │   └── ErrorResponse.java           # Error DTO
│   └── exception/
│       └── GlobalExceptionHandler.java  # Graceful error handling
└── test/java/com/chitkara/bfhl/
    └── BfhlApiApplicationTests.java     # 13 test cases
```

## Deploy to Render

1. Push this repo to GitHub.
2. On [render.com](https://render.com) → **New Web Service** → connect repo.
3. Set environment variables:
   - `APP_USER_FULL_NAME` → your full name (lowercase)
   - `APP_USER_DOB`       → ddmmyyyy
   - `APP_USER_EMAIL`     → your email
   - `APP_USER_ROLL_NUMBER` → your roll number
4. Build command: `mvn clean package -DskipTests`
5. Start command: `java -jar target/bfhl-api-1.0.0.jar`

## Deploy to Railway

1. Push to GitHub.
2. New project → Deploy from GitHub repo.
3. Set same env vars as above.
4. Railway auto-detects Maven and builds.

## Example Requests

### Example A
```json
POST /bfhl
{"data": ["a", "1", "334", "4", "R", "$"]}
```
```json
{
  "is_success": true,
  "user_id": "john_doe_17091999",
  "email": "john@xyz.com",
  "roll_number": "ABCD123",
  "odd_numbers": ["1"],
  "even_numbers": ["334", "4"],
  "alphabets": ["A", "R"],
  "special_characters": ["$"],
  "sum": "339",
  "concat_string": "Ra"
}
```

### concat_string Logic
1. Collect every individual alphabetic character from the input (left to right).
2. Reverse the full collection.
3. Apply alternating caps: index 0 → UPPER, index 1 → lower, index 2 → UPPER, ...
