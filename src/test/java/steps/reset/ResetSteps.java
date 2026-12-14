package steps.reset;

import configuration.AppConfig;
import configuration.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import steps.common.ApiCommonSteps;
import steps.common.BaseApiSteps;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ResetSteps extends BaseApiSteps {
    private static final Logger logger = LoggerFactory.getLogger(ResetSteps.class);
    private final ApiCommonSteps apiCommonSteps;

    public ResetSteps(AppConfig appConfig, ScenarioContext scenarioContext, ApiCommonSteps apiCommonSteps) {
        super(appConfig, scenarioContext);
        this.apiCommonSteps = apiCommonSteps;
    }

    @Given("the application state is reset")
    public void theApplicationStateIsReset() {
        logger.info("Starting application state reset.");
        apiCommonSteps.theAPIBaseURLIsConfigured();
        iSendAPOSTRequestTo("/api/test/reset");
        assertEquals(200, scenarioContext.getResponse().getStatusCode(), "Reset API should return HTTP 200");
        assertEquals("RESET_COMPLETED", scenarioContext.getResponse().jsonPath().getString("status"), "Reset status should be RESET_COMPLETED");
        logger.info("Application state reset completed successfully.");
    }

    @When("I send a POST request to {string}")
    public void iSendAPOSTRequestTo(String resourcePath) {
        logger.info("Sending POST request to: {}", resourcePath);
        Response response = given().header("accept", "*/*").when().post(resourcePath).then().extract().response();
        scenarioContext.setResponse(response);
        logger.info("POST request completed. HTTP Status: {}", response.getStatusCode());
    }

    @Then("the application state reset response should be:")
    public void theApplicationStateResetResponseShouldBe(Map<String, String> expectedValues) {
        Response response = scenarioContext.getResponse();
        assertNotNull(response, "Reset response should not be null");
        logger.info("Validating application reset response. Expected fields: {}", expectedValues.keySet());
        expectedValues.forEach((field, expectedValue) -> {
            String actualValue = response.jsonPath().getString(field);
            logger.info("Validating reset response field '{}'. Expected: {}, Actual: {}", field, expectedValue, actualValue);
            assertEquals(expectedValue, actualValue, "Unexpected value for field: " + field);
        });
        logger.info("Application reset response validation passed.");
        Allure.addAttachment("Reset Response Validation", "application/json", response.asPrettyString());
    }

}
