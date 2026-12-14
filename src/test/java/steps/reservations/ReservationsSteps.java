package steps.reservations;

import configuration.AppConfig;
import configuration.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.ReservationRequest;
import models.ReservationResponse;
import org.assertj.core.api.SoftAssertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import steps.common.BaseApiSteps;
import validators.GenericValidator;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class ReservationsSteps extends BaseApiSteps {
    private static final SoftAssertions softly = new SoftAssertions();
    private static final Logger logger = LoggerFactory.getLogger(ReservationsSteps.class);

    public ReservationsSteps(AppConfig appConfig, ScenarioContext scenarioContext) {
        super(appConfig, scenarioContext);
    }

    @Then("the reservations list should contain the following IDs:")
    public void theReservationsListShouldContainTheFollowingIds(List<Integer> expectedIds) {
        List<ReservationResponse> reservationResponses = (List<ReservationResponse>) scenarioContext.getContext().get("items");
        assertNotNull(reservationResponses, "Reservations list should not be null");
        List<Integer> actualIds = reservationResponses.stream().map(ReservationResponse::getId).collect(Collectors.toList());
        logger.info("Validating reservation IDs. Expected: {}, Actual: {}", expectedIds, actualIds);
        for (Integer expectedId : expectedIds) {
            softly.assertThat(actualIds).as("Reservation ID %s should exist", expectedId).contains(expectedId);
        }
        softly.assertAll();
        logger.info("Reservation IDs validation passed.");
        Allure.addAttachment("Reservations IDs validation", "text/plain", "Expected IDs: " + expectedIds + "\nActual IDs: " + actualIds);
    }

    @Then("the reservations list should be empty")
    public void theReservationsListShouldBeEmpty() {
        List<ReservationResponse> reservationResponses = (List<ReservationResponse>) scenarioContext.getContext().get("items");
        assertNotNull(reservationResponses, "Reservations list should not be null");
        logger.info("Validating that reservations list is empty. Actual size: {}", reservationResponses.size());
        assertTrue(reservationResponses.isEmpty(), "Reservations list should be empty");
        logger.info("Reservations list is empty as expected.");
    }

    @Given("the following reservations already exist:")
    public void theFollowingReservationsAlreadyExist(List<Map<String, String>> reservations) {
        logger.info("Creating {} reservations as test preconditions.", reservations.size());
        for (Map<String, String> reservation : reservations) {
            ReservationRequest requestBody = buildReservationRequest(reservation);
            Response createResponse = createReservation(requestBody);
            createResponse.then().statusCode(201);
            logger.info("Reservation created successfully. Room ID: {}, HTTP Status: {}", requestBody.getRoomId(), createResponse.getStatusCode());
        }
        logger.info("All {} precondition reservations created successfully.", reservations.size());
    }

    @Given("I have the following reservation request:")
    public void iHaveTheFollowingReservationRequest(List<Map<String, String>> reservations) {
        ReservationRequest requestBody = buildReservationRequest(reservations.get(0));
        scenarioContext.setReservationRequest(requestBody);
        logger.info("Reservation request prepared successfully for Room ID: {}", requestBody.getRoomId());
    }

    @When("I create the reservation")
    public void iCreateTheReservation() {
        logger.info("Sending POST request to create a reservation.");
        response = createReservation(scenarioContext.getReservationRequest());
        scenarioContext.setResponse(response);
        logger.info("Reservation creation request completed. HTTP Status: {}", response.getStatusCode());
    }

    @Then("the created reservation should have the following details:")
    public void theCreatedReservationShouldHaveTheFollowingDetails(DataTable dataTable) {
        ReservationResponse reservation = (ReservationResponse) scenarioContext.getContext().get("items");
        Map<String, String> expectedDetails = dataTable.asMap(String.class, String.class);
        logger.info("Validating created reservation details. Reservation ID: {}", reservation.getId());
        GenericValidator.validateDetails(Collections.singletonList(reservation), "roomId", expectedDetails.get("roomId"), expectedDetails);
        logger.info("Created reservation details validation passed.");
    }

    @Then("the reservation response should be:")
    public void theReservationResponseShouldBe(DataTable dataTable) {
        theCreatedReservationShouldHaveTheFollowingDetails(dataTable);
        ReservationResponse cancelReservation = (ReservationResponse) scenarioContext.getContext().get("items");
        Map<String, String> expectedDetails = dataTable.asMap(String.class, String.class);
        logger.info("Validating cancel reservation details. Reservation ID: {}", cancelReservation.getId());
        GenericValidator.validateDetails(Collections.singletonList(cancelReservation), "roomId", expectedDetails.get("roomId"), expectedDetails);
        logger.info("Created cancel details validation passed.");
    }

    @Then("the response error message should be {string}")
    public void theResponseErrorMessageShouldBe(String expectedMessage) {
        String actualMessage = scenarioContext.getResponse().jsonPath().getString("message");
        logger.info("Validating error message. Expected: '{}', Actual: '{}'", expectedMessage, actualMessage);
        assertEquals(expectedMessage, actualMessage, "Unexpected response error message");
        logger.info("Error message validation passed.");
    }

}