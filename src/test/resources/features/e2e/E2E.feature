@e2e @reservationLifecycle @positive
Feature: Reservation End-to-End Workflows

  Background:
    Given the application state is reset
    And the API base URL is configured

  @e2e @positive
  Scenario: Complete reservation lifecycle from availability check to cancellation
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T10:00:00Z |
      | endTime   | 2030-06-10T11:00:00Z |
    And the response is converted to "RoomAvailability" objects
    Then the response status code should be 200
    And the room availability response should be:
      | roomId    | 1    |
      | available | true |
    Given I have the following reservation request:
      | roomId | employeeEmail        | startTime            | endTime              |
      | 1      | employee@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |
    When I create the reservation
    And the response is converted to "Reservation" objects
    Then the response status code should be 201
    And the created reservation should have the following details:
      | roomId        | 1                    |
      | employeeEmail | employee@example.com |
      | status        | ACTIVE               |
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T10:00:00Z |
      | endTime   | 2030-06-10T11:00:00Z |
    And the response is converted to "RoomAvailability" objects
    Then the response status code should be 200
    And the room availability response should be:
      | roomId    | 1     |
      | available | false |
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the item with ID 1 should have the following details:
      | roomId        | 1                    |
      | employeeEmail | employee@example.com |
      | status        | ACTIVE               |
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 1 |
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the reservation response should be:
      | id            | 1                    |
      | roomId        | 1                    |
      | employeeEmail | employee@example.com |
      | startTime     | 2030-06-10T10:00:00Z |
      | endTime       | 2030-06-10T11:00:00Z |
      | status        | CANCELLED            |
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T10:00:00Z |
      | endTime   | 2030-06-10T11:00:00Z |
    And the response is converted to "RoomAvailability" objects
    Then the response status code should be 200
    And the room availability response should be:
      | roomId    | 1    |
      | available | true |

  @reservationConflict @negative
  Scenario: Prevent two employees from booking the same room for overlapping intervals
    Given I have the following reservation request:
      | roomId | employeeEmail         | startTime            | endTime              |
      | 1      | employee1@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |
    When I create the reservation
    Then the response status code should be 201
    Given I have the following reservation request:
      | roomId | employeeEmail         | startTime            | endTime              |
      | 1      | employee2@example.com | 2030-06-10T10:30:00Z | 2030-06-10T11:30:00Z |
    When I create the reservation
    Then the response status code should be 409
    And the response error message should be "Room already has an active reservation in this interval"
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the item with ID 1 should have the following details:
      | roomId        | 1                     |
      | employeeEmail | employee1@example.com |
      | status        | ACTIVE                |
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the reservations list should contain the following IDs:
      | 1 |

  @reservationLifecycle @positive
  Scenario: Allow another employee to book a room after cancellation
    Given I have the following reservation request:
      | roomId | employeeEmail         | startTime            | endTime              |
      | 1      | employee1@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |
    When I create the reservation
    And the response is converted to "Reservation" objects
    Then the response status code should be 201
    When I send a POST request to "/api/reservations/{id}/cancel" with path parameter:
      | id | 1 |
    Then the response status code should be 200
    Given I have the following reservation request:
      | roomId | employeeEmail         | startTime            | endTime              |
      | 1      | employee2@example.com | 2030-06-10T10:30:00Z | 2030-06-10T11:30:00Z |
    When I create the reservation
    And the response is converted to "Reservation" objects
    Then the response status code should be 201
    And the created reservation should have the following details:
      | roomId        | 1                     |
      | employeeEmail | employee2@example.com |
      | status        | ACTIVE                |
    When I send a GET request to "/api/reservations"
    And the response is converted to "Reservation" objects
    Then the response status code should be 200
    And the reservations list should contain the following IDs:
      | 1 |
      | 2 |