<<<<<<< HEAD
# Meeting Room Booking API – Automated Tests

## 1. Project Overview

This project contains an automated API test suite for the **Meeting Room Booking API**.

The tests are implemented using:

- **Java 8** – Programming language
- **Maven** – Dependency management and build automation
- **Cucumber 7** – BDD test scenarios using Gherkin
- **JUnit 5** – Test execution
- **Rest Assured** – REST API testing
- **Spring Framework** – Configuration and dependency injection
- **Allure** – Test reporting

## 2. Application Under Test

The automation suite covers the following API endpoints:

| Method | Endpoint                        | Description                  |
|--------|---------------------------------|------------------------------|
| POST   | `/api/test/reset`               | Reset application test data  |
| GET    | `/api/rooms`                    | Retrieve all meeting rooms   |
| GET    | `/api/rooms/{id}`               | Retrieve a room by ID        |
| GET    | `/api/rooms/{id}/availability`  | Check room availability      |
| GET    | `/api/reservations`             | Retrieve all reservations    |
| POST   | `/api/reservations`             | Create a reservation         |
| GET    | `/api/reservations/{id}`        | Retrieve a reservation by ID |
| POST   | `/api/reservations/{id}/cancel` | Cancel a reservation         |

## 3. Prerequisites

Before running the tests, make sure the following are installed:

- Java JDK 8
- Apache Maven 3.8+
- Git
- Docker (if the application is started using Docker Compose)

Verify the installations:

```bash
  java -version
  mvn -version
  docker --version
```

## 4. Start the Application

Start the Meeting Room Booking API using Docker Compose:

```bash
  docker compose up -d
```

Make sure the application is available at:

```text
    http://localhost:8080
```

## 5. Run the Tests

Run the complete test suite:

```bash
  mvn clean test
```

### Override the API Base URL

The API base URL can be configured at execution time using the `apiBaseUrl` system property:

```bash
  mvn clean test -DapiBaseUrl=http://localhost:8080
```

The application resolves the API base URL in the following order:

1. Maven/JVM system property (`apiBaseUrl`)
2. Environment variable (`apiBaseUrl`)
3. Application configuration (`application.properties`)

To test an unavailable endpoint or an incorrect server configuration:

```bash
  mvn clean test -DapiBaseUrl=http://localhost:8081
```

### Run Tests Using Cucumber Tags

Run only room availability scenarios:

```bash
  mvn clean test -DapiBaseUrl=http://localhost:8080 "-Dcucumber.filter.tags=@roomAvailability and not @ignore"
```

Run negative scenarios:

```bash
  mvn clean test "-Dcucumber.filter.tags=@negative"
```

## 6. Feature File Annotations

Cucumber tags are used to organize feature files and allow selective test execution.

### Feature Files and Tags

#### Running Tests by Annotation

| Feature                          | Annotations                                                                          | Description                                |
|----------------------------------|--------------------------------------------------------------------------------------|--------------------------------------------|
| Reservation End-to-End Workflows | `@e2e @reservationLifecycle @positive`                                               | End-to-end reservation lifecycle scenarios |
| Cancel Reservation               | `@reservations @cancelReservations`                                                  | Reservation cancellation scenarios         |
| Create Reservations              | `@reservations @createReservations`                                                  | Reservation creation scenarios             |
| Get Reservations                 | `@reservations @getReservations`                                                     | Retrieve reservation scenarios             |
| Check room availability          | `@reservations @createReservations @reservations @getReservations @roomAvailability` | Room availability scenarios                |
| Reset Application State          | `@restApplication`                                                                   | Reset application state                    |
| Rooms                            | `@rooms`                                                                             | Meeting room retrieval scenarios           |

Combine annotations to execute specific groups:

```bash
  mvn clean test "-Dcucumber.filter.tags=@reservations and not @ignore"
```

## 7. Test Results and Reports

After test execution, the results are available in the following directories:

| Directory                         | Description                  |
|-----------------------------------|------------------------------|
| `target/surefire-reports`         | Maven test execution reports |
| `target/allure-results`           | Raw Allure test results      |
| `target/site/allure-maven-plugin` | Generated Allure HTML report |

### Generate and Open the Allure Report

```bash
mvn allure:serve
```

### Generate the Report Without Opening the Browser

```bash
mvn allure:report
```

## Project Execution Summary

Start the application:

```bash
  docker compose up -d
```

Run all tests:

```bash
  mvn clean test -DapiBaseUrl=http://localhost:8080
```

Generate the Allure report:

```bash
  mvn allure:serve
```

Stop the application:

```bash
  docker compose down
```
=======
# MeetingRoomBookingAutomation
MeetingRoomBookingAutomation
>>>>>>> cc9d6a9a6e63a65b1302b6ce67915af19ec888fc
