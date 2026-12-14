@rooms
Feature: Rooms

  Background:
    Given the API base URL is configured
    Given the application state is reset

  @positive
  Scenario: Successfully retrieve all rooms
    When I send a GET request to "/api/rooms"
    Then the response status code should be 200
    And the response should match the rooms JSON schema
    And the response body should contain a list of rooms
    And the response should contain 3 rooms

  @positive
  Scenario Outline: Verify the details of all returned rooms
    When I send a GET request to "/api/rooms"
    And the response is converted to "Room" objects
    Then the response status code should be 200
    And the item with ID <id> should have the following details:
      | name     | <name>     |
      | capacity | <capacity> |
      | location | <location> |
    Examples:
      | id | name    | capacity | location |
      | 1  | Atlas   | 4        | Floor 1  |
      | 2  | Orion   | 8        | Floor 2  |
      | 3  | Phoenix | 12       | Floor 3  |

  @positive
  Scenario: Verify that all rooms have valid mandatory fields
    When I send a GET request to "/api/rooms"
    And the response is converted to "Room" objects
    Then the response status code should be 200
    And each item should satisfy the following validations:
      | id       | non-null  |
      | name     | non-empty |
      | capacity | positive  |
      | location | non-empty |

  @positive
  Scenario: Get room by ID
    When I send a GET request to "/api/rooms/{id}" with path parameter:
      | id | 1 |
    Then the response status code should be 200
    And the room should have the following details:
      | field    | value   |
      | id       | 1       |
      | name     | Atlas   |
      | capacity | 4       |
      | location | Floor 1 |

  @negative
  Scenario: Get room by non-existing ID
    When I send a GET request to "/api/rooms/{id}" with path parameter:
      | id | 5 |
    Then the response status code should be 404
    And the error response should contain the following details:
      | field   | value             |
      | status  | 404               |
      | error   | Not Found         |
      | message | Room not found: 5 |

  @negative
  Scenario Outline: Get room with invalid ID
    When I send a GET request to "/api/rooms/<id>"
    Then the response status code should be 400
    Examples:
      | id  |
      | abc |
      | !@# |