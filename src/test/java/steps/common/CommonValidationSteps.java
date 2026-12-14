package steps.common;

import configuration.AppConfig;
import configuration.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import models.ReservationResponse;
import models.RoomAvailabilityResponse;
import models.RoomResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import validators.GenericValidator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommonValidationSteps extends BaseApiSteps {
    private static final Logger logger = LoggerFactory.getLogger(CommonValidationSteps.class);
    private static final Map<String, Class<?>> MODELS = new HashMap<>();

    static {
        MODELS.put("room", RoomResponse.class);
        MODELS.put("reservation", ReservationResponse.class);
        MODELS.put("roomavailability", RoomAvailabilityResponse.class);
        logger.info("Registered supported response models: {}", MODELS.keySet());
    }

    public CommonValidationSteps(AppConfig appConfig, ScenarioContext scenarioContext) {
        super(appConfig, scenarioContext);
    }

    @Then("each item should satisfy the following validations:")
    public void eachItemShouldSatisfyTheFollowingValidations(Map<String, String> expectedDetails) {
        List<?> items = (List<?>) scenarioContext.getContext().get("items");
        logger.info("Validating {} items against {} expected conditions.", items.size(), expectedDetails.size());
        GenericValidator.validateEach(items, expectedDetails);
        logger.info("All {} items passed the validation.", items.size());
    }

    @When("the response is converted to {string} objects")
    public void theResponseIsConvertedToObjects(String modelName) {
        logger.info("Converting API response to '{}' objects.", modelName);
        Class<?> modelClass = MODELS.get(modelName.toLowerCase());
        if (modelClass == null) {
            logger.error("Unsupported response model: {}", modelName);
            throw new IllegalArgumentException("Unsupported model: " + modelName);
        }
        Object jsonResponse = scenarioContext.getResponse().jsonPath().get("$");
        if (jsonResponse instanceof List<?>) {
            List<?> items = scenarioContext.getResponse().jsonPath().getList("$", modelClass);
            scenarioContext.getContext().put("items", items);
            logger.info("Successfully converted response into {} '{}' objects.", items.size(), modelName);
        } else {
            Object item = scenarioContext.getResponse().as(modelClass);
            scenarioContext.getContext().put("items", item);
            logger.info("Successfully converted response into a single '{}' object.", modelName);
        }
    }

    @Then("the item with ID {int} should have the following details:")
    public void theItemWithIdShouldHaveTheFollowingDetails(int id, DataTable dataTable) {
        Map<String, String> expectedDetails = dataTable.asMap(String.class, String.class);
        List<?> items = (List<?>) scenarioContext.getContext().get("items");
        logger.info("Validating details for item ID: {}. Expected fields: {}", id, expectedDetails.keySet());
        GenericValidator.validateDetails(items, "id", id, expectedDetails);
        logger.info("All validations passed for item ID: {}", id);
    }

}
