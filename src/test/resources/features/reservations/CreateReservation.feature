@reservations @createReservations
Feature: Create Reservation

  Background:
    Given the application state is reset
    And the API base URL is configured

  @positive
  Scenario: Successfully create a reservation
    Given I have the following reservation request:
      | roomId | employeeEmail        | startTime            | endTime              |
      | 1      | employee@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |
    When I create the reservation
    And the response is converted to "Reservation" objects
    Then the response status code should be 201
    And the created reservation should have the following details:
      | roomId        | 1                    |
      | employeeEmail | employee@example.com |
      | startTime     | 2030-06-10T10:00:00Z |
      | endTime       | 2030-06-10T11:00:00Z |
      | status        | ACTIVE               |

  @negative
  Scenario: Create reservation for a room with an existing active reservation
    Given I have the following reservation request:
      | roomId | employeeEmail        | startTime            | endTime              |
      | 1      | employee@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |
    When I create the reservation
    And the response is converted to "Reservation" objects
    Then the response status code should be 201
    When I have the following reservation request:
      | roomId | employeeEmail        | startTime            | endTime              |
      | 1      | employee@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |
    And I create the reservation
    Then the response status code should be 409
    And the response error message should be "Room already has an active reservation in this interval"

  @negative
  Scenario Outline: Create reservation with invalid request data
    Given I have the following reservation request:
      | roomId   | employeeEmail | startTime   | endTime   |
      | <roomId> | <email>       | <startTime> | <endTime> |
    When I create the reservation
    Then the response status code should be <statusCode>
    And the response error message should be "<errorMessage>"
    Examples:
      | roomId | email                | startTime            | endTime              | statusCode | errorMessage                                       |
      | 1      | employee@example.com | 2032-06-10T10:00:00Z | 2030-06-10T11:00:00Z | 400        | startTime must be strictly earlier than endTime    |
      | 1      | invalid-email        | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z | 400        | employeeEmail: must be a well-formed email address |
      | 1      | employee@example.com | 2030-06-10T10:00:00Z | 2030-06-10T10:10:00Z | 400        | Duration must be between 15 minutes and 4 hours    |