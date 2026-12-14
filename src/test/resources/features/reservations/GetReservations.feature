@reservations @getReservations
Feature: Get all reservations

  Background:
    Given the application state is reset
    And the following reservations already exist:
      | roomId | employeeEmail         | startTime            | endTime              |
      | 1      | employee1@example.com | 2021-06-10T10:00:00Z | 2021-06-10T11:00:00Z |
      | 1      | employee2@example.com | 2022-06-10T10:00:00Z | 2022-06-10T11:00:00Z |
      | 2      | employee3@example.com | 2023-06-10T11:00:00Z | 2023-06-10T12:00:00Z |
      | 2      | employee4@example.com | 2024-06-10T11:00:00Z | 2024-06-10T12:00:00Z |
      | 3      | employee5@example.com | 2025-06-10T12:00:00Z | 2025-06-10T13:00:00Z |
      | 3      | employee6@example.com | 2026-06-10T12:00:00Z | 2026-06-10T13:00:00Z |

  @positive
  Scenario: Get all reservations successfully
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the response body should not be empty
    And the response should match the reservations JSON schema
    And each item should satisfy the following validations:
      | id            | non-null  |
      | roomId        | positive  |
      | employeeEmail | non-empty |
      | startTime     | non-null  |
      | endTime       | non-null  |
      | status        | non-empty |

  @positive
  Scenario: Get reservations and validate reservation details
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the item with ID 1 should have the following details:
      | roomId        | 1                     |
      | employeeEmail | employee1@example.com |
      | startTime     | 2021-06-10T10:00:00Z  |
      | endTime       | 2021-06-10T11:00:00Z  |
      | status        | ACTIVE                |

  @positive
  Scenario: Get reservations and validate all returned reservation IDs
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the reservations list should contain the following IDs:
      | 1 |
      | 2 |
      | 3 |

  @positive
  Scenario: Get reservations when no reservations exist
    Given the application state is reset
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the reservations list should be empty