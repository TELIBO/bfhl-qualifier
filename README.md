# Bajaj Finserv Health - Qualifier Challenge

## Overview
This is a Spring Boot application that automatically:
1. Sends a POST request on startup to generate a webhook
2. Solves a SQL problem based on the registration number
3. Submits the solution to the webhook URL using JWT authentication

## Requirements
- Java 17 or higher
- Maven 3.6+

## How to Build

### Build the JAR file:
```bash
mvn clean package
```

The JAR file will be created in the `target` directory as `bfhl-qualifier.jar`

## How to Run

### Run the application:
```bash
java -jar target/bfhl-qualifier.jar
```

Or using Maven:
```bash
mvn spring-boot:run
```

## Configuration

You can modify the following in `QualifierService.java`:
- **Name**: Change "John Doe" in the `generateWebhook()` method
- **Registration Number**: Change "REG12347" 
- **Email**: Change "john@example.com"
- **SQL Solution**: Update the SQL query in `getQuestion1Solution()` or `getQuestion2Solution()` methods

## Important Notes

- **No Controllers**: The application runs automatically on startup using `@EventListener(ApplicationReadyEvent.class)`
- **Registration Number Logic**: 
  - If last two digits are ODD → Uses Question 1 solution
  - If last two digits are EVEN → Uses Question 2 solution
- **JWT Authentication**: The access token from the webhook response is used in the Authorization header

## Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/bfhl/qualifier/
│   │       ├── QualifierApplication.java (Main application)
│   │       ├── config/
│   │       │   └── AppConfig.java (RestTemplate configuration)
│   │       ├── model/
│   │       │   ├── WebhookRequest.java
│   │       │   ├── WebhookResponse.java
│   │       │   └── SolutionRequest.java
│   │       └── service/
│   │           └── QualifierService.java (Main logic)
│   └── resources/
│       └── application.properties
└── pom.xml
```

## Submission

1. **GitHub Repository**: Push this code to a public GitHub repository
2. **JAR File**: Include the JAR file in the repository
3. **RAW Download Link**: Provide the raw downloadable link to the JAR file from GitHub

Example:
```
https://github.com/username/bfhl-qualifier/raw/main/target/bfhl-qualifier.jar
```

## API Endpoints Used

1. **Generate Webhook**:
   - URL: `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
   - Method: POST
   - Body: `{ "name": "...", "regNo": "...", "email": "..." }`

2. **Submit Solution**:
   - URL: `https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA`
   - Method: POST
   - Headers: `Authorization: <accessToken>`
   - Body: `{ "finalQuery": "..." }`

## License
MIT
