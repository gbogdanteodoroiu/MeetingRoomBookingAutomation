package steps.common;

import configuration.AppConfig;
import configuration.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class ApiCommonSteps extends BaseApiSteps {
    private static final Logger logger = LoggerFactory.getLogger(ApiCommonSteps.class);

    public ApiCommonSteps(AppConfig appConfig, ScenarioContext scenarioContext) {
        super(appConfig, scenarioContext);
    }

    @Given("the API base URL is configured")
    public void theAPIBaseURLIsConfigured() {
        String endpoint;
        if (System.getProperty("apiBaseUrl") != null && !System.getProperty("apiBaseUrl").isEmpty()) {
            endpoint = System.getProperty("apiBaseUrl");
            logger.info("API Base URL loaded from Maven/JVM system property: {}", endpoint);
        } else if (System.getenv("apiBaseUrl") != null && !System.getenv("apiBaseUrl").isEmpty()) {
            endpoint = System.getenv("apiBaseUrl");
            logger.info("API Base URL loaded from environment variable: {}", endpoint);
        } else {
            endpoint = appConfig.getApiBaseUrl();
            logger.info("API Base URL loaded from application.properties: {}", endpoint);
        }
        RestAssured.baseURI = endpoint;
    }

    @When("I send a GET request to {string}")
    public void iSendAGETRequestTo(String resourcePath) {
        logger.info("Sending GET request to: {}{}", endpoint, resourcePath);
        response = given()
                .header("Accept", "*/*").when().get(resourcePath);
        scenarioContext.setResponse(response);
        logger.info("GET request completed. HTTP Status: {}", response.getStatusCode());
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatusCode) {
        assertEquals(expectedStatusCode, scenarioContext.getResponse().getStatusCode());
        logger.info("Validating response status code. Expected: {}, Actual: {}", expectedStatusCode, scenarioContext.getResponse().getStatusCode());
        Allure.addAttachment("Reset API - Response", "Status Code: " + scenarioContext.getResponse().getStatusCode() + "\nResponse Body:\n" + scenarioContext.getResponse().asPrettyString());
    }

    @Then("the error response should contain the following details:")
    public void theErrorResponseShouldContainTheFollowingDetails(DataTable dataTable) {
        List<Map<String, String>> expectedDetails = dataTable.asMaps(String.class, String.class);
        logger.info("Validating error response fields. Number of fields: {}", expectedDetails.size());
        expectedDetails.forEach(detail -> {
            String field = detail.get("field");
            String expectedValue = detail.get("value");
            String actualValue = scenarioContext.getResponse().jsonPath().getString(field);
            logger.debug("Validating error field '{}'. Expected: {}, Actual: {}", field, expectedValue, actualValue);
            assertEquals(expectedValue, actualValue, "Error response field mismatch: " + field);
        });
        logger.info("Error response validation completed successfully.");
        Allure.addAttachment("Error response validation", "application/json", scenarioContext.getResponse().asPrettyString());
    }

    @Then("the response body should not be empty")
    public void theResponseBodyShouldNotBeEmpty() {
        String responseBody = scenarioContext.getResponse().getBody().asString();
        logger.info("Validating that the response body is not empty.");
        assertNotNull(responseBody, "Response body should not be null");
        assertFalse(responseBody.trim().isEmpty(), "Response body should not be empty");
        logger.info("Response body validation completed successfully.");
        Allure.addAttachment("Response Body Validation", "text/plain", "Response body is not empty.\n\n" + responseBody);
    }

    @Then("the response should match the rooms JSON schema")
    public void theResponseShouldMatchTheRoomsJSONSchema() {
        validateJsonSchema("schemas/GetRoomsSchema.json");
    }

    @Then("the response should match the reservations JSON schema")
    public void theResponseShouldMatchTheReservationsJSONSchema() {
        validateJsonSchema("schemas/GetReservationsSchema.json");
    }
}
