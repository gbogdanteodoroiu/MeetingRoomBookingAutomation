package steps.common;

import configuration.AppConfig;
import configuration.ScenarioContext;
import io.qameta.allure.Allure;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;
import models.ReservationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@RequiredArgsConstructor
public abstract class BaseApiSteps {

    private static final Logger logger = LoggerFactory.getLogger(BaseApiSteps.class);
    protected final AppConfig appConfig;
    protected final ScenarioContext scenarioContext;
    protected String endpoint;
    protected Response response;

    protected void attachResponse() {
        Allure.addAttachment("Rooms API Response", "application/json", new ByteArrayInputStream(scenarioContext.getResponse().asString().getBytes(StandardCharsets.UTF_8)), ".json");
    }

    protected void validateJsonSchema(String schemaPath) {
        logger.info("Starting JSON schema validation using: {}", schemaPath);
        try {
            response.then().assertThat().body(matchesJsonSchemaInClasspath(schemaPath));
            logger.info("JSON schema validation passed: {}", schemaPath);
        } catch (Exception e) {
            logger.error("JSON schema validation failed: {}. Reason: {}", schemaPath, e.getMessage());
            throw new AssertionError("JSON Schema validation failed for: " + schemaPath + ". Reason: " + e.getMessage(), e);
        }
    }

    protected ReservationRequest buildReservationRequest(Map<String, String> reservation) {
        return new ReservationRequest(Integer.parseInt(reservation.get("roomId")), reservation.get("employeeEmail"), reservation.get("startTime"), reservation.get("endTime"));
    }

    protected Response createReservation(ReservationRequest requestBody) {
        return given().contentType(ContentType.JSON).body(requestBody).when().post("/api/reservations");
    }

}
