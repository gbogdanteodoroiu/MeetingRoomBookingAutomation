package steps.common;

import apiRequest.ApiRequestHelper;
import configuration.ScenarioContext;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.Map;

public class ApiRequestSteps {

    private final ScenarioContext scenarioContext;

    public ApiRequestSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
    }

    @When("I send a {word} request to {string} with path parameter:")
    public void iSendARequestWithPathParameter(String method, String endpoint, Map<String, String> parameters) {
        Response response = ApiRequestHelper.sendRequestWithParameters(method, endpoint, parameters);
        scenarioContext.setResponse(response);
    }
}
