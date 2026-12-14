@restApplication
Feature: Reset Application State

  Background:
    Given the API base URL is configured

  @positive
  Scenario: Reset application state successfully
    When I send a POST request to "/api/test/reset"
    Then the response status code should be 200

  @positive
  Scenario: Validate reset response body
    When I send a POST request to "/api/test/reset"
    Then the response status code should be 200
    And the application state reset response should be:
      | status | RESET_COMPLETED |

  @positive
  Scenario: Reset application state multiple times
    When I send a POST request to "/api/test/reset"
    Then the response status code should be 200
    When I send a POST request to "/api/test/reset"
    Then the response status code should be 200
    And the application state reset response should be:
      | status | RESET_COMPLETED |

  @negative
  Scenario: Reject unsupported HTTP method
    When I send a GET request to "/api/test/reset"
    Then the response status code should be 405

  @negative
  Scenario: Return not found for invalid reset endpoint
    When I send a POST request to "/api/test/invalid-reset"
    Then the response status code should be 404