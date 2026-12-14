@reservations @cancelReservations
Feature: Cancel Reservation

  Background:
    Given the application state is reset
    And the API base URL is configured
    And the following reservations already exist:
      | roomId | employeeEmail         | startTime            | endTime              |
      | 1      | employee1@example.com | 2021-06-10T10:00:00Z | 2021-06-10T11:00:00Z |

  @positive
  Scenario: Successfully cancel an existing reservation
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 1 |
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the reservation response should be:
      | id            | 1                     |
      | roomId        | 1                     |
      | employeeEmail | employee1@example.com |
      | startTime     | 2021-06-10T10:00:00Z  |
      | endTime       | 2021-06-10T11:00:00Z  |
      | status        | CANCELLED             |

  @positive
  Scenario: Verify reservation status is updated after cancellation
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 1 |
    Then the response status code should be 200
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the item with ID 1 should have the following details:
      | roomId        | 1                     |
      | employeeEmail | employee1@example.com |
      | startTime     | 2021-06-10T10:00:00Z  |
      | endTime       | 2021-06-10T11:00:00Z  |
      | status        | CANCELLED             |

  @negative
  Scenario: Cancel a non-existing reservation
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 999 |
    Then the response status code should be 404

  @negative
  Scenario: Cancel a reservation with ID zero
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 0 |
    Then the response status code should be 404
    And the response error message should be "Reservation not found: 0"

  @negative
  Scenario: Cancel a reservation with a negative ID
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | -1 |
    Then the response status code should be 404
    And the response error message should be "Reservation not found: -1"

  @negative
  Scenario: Cancel a reservation with an invalid ID
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | abc |
    Then the response status code should be 400
    And the response error message should be "Invalid request: check required fields, parameter types and ISO 8601 timestamps with offsets"

  # TODO: Verify repeated cancellation of the same reservation.
  # Calling POST /api/reservations/{id}/cancel multiple times for the same reservation
  # currently returns CANCELLED every time, without indicating that the reservation# was already cancelled. Consider returning an informative message such as
  # "Reservation already cancelled".
  @negative
  Scenario: Cancel an already cancelled reservation
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 1 |
    Then the response status code should be 200
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 1 |
    Then the response status code should be 200