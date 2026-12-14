@roomAvailability
Feature: Check room availability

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
  Scenario: Check availability of an existing room
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T10:00:00Z |
      | endTime   | 2030-06-10T11:00:00Z |
    And the response is converted to "RoomAvailability" objects
    Then the response status code should be 200
    And the room availability response should be:
      | roomId    | 1    |
      | available | true |

  @negative
  Scenario: Check availability of a room with an overlapping reservation
    Given the following reservations already exist:
      | roomId | employeeEmail        | startTime            | endTime              |
      | 1      | employee@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T10:30:00Z |
      | endTime   | 2030-06-10T11:30:00Z |
    And the response is converted to "RoomAvailability" objects
    Then the response status code should be 200
    And the room availability response should be:
      | roomId    | 1     |
      | available | false |

  @negative
  Scenario: Check availability when startTime is later than endTime
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T11:00:00Z |
      | endTime   | 2030-06-10T10:00:00Z |
    Then the response status code should be 400
    And the response error message should be "startTime must be strictly earlier than endTime"

  @negative
  Scenario: Check availability when startTime equals endTime
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T10:00:00Z |
      | endTime   | 2030-06-10T10:00:00Z |
    Then the response status code should be 400
    And the response error message should be "startTime must be strictly earlier than endTime"

  @negative
  Scenario: Check availability of a non-existing room
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 52                   |
      | startTime | 2030-06-10T10:00:00Z |
      | endTime   | 2030-06-10T11:00:00Z |
    Then the response status code should be 404
    And the response error message should be "Room not found: 52"

  @negative
  Scenario: Check availability when requested duration is less than 15 minutes
    When I send a GET request to "/api/rooms/{id}/availability" with path parameter:
      | id        | 1                    |
      | startTime | 2030-06-10T10:00:00Z |
      | endTime   | 2030-06-10T10:10:00Z |
    Then the response status code should be 400
    And the response error message should be "Duration must be between 15 minutes and 4 hours"