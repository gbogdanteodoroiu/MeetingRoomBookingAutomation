package steps.rooms;

import configuration.AppConfig;
import configuration.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import models.RoomAvailabilityResponse;
import models.RoomResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import steps.common.BaseApiSteps;
import validators.GenericValidator;
import validators.RoomValidator;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class RoomsSteps extends BaseApiSteps {
    private static final Logger logger = LoggerFactory.getLogger(RoomsSteps.class);

    @Bean
    public RoomValidator roomValidator() {
        return new RoomValidator();
    }

    public RoomsSteps(AppConfig appConfig, ScenarioContext scenarioContext) {
        super(appConfig, scenarioContext);
    }

    @Then("the response body should contain a list of rooms")
    public void theResponseBodyShouldContainAListOfRooms() {
        logger.info("Deserializing API response into a list of rooms.");
        List<RoomResponse> roomResponses = scenarioContext.getResponse().jsonPath().getList(".", RoomResponse.class);
        attachResponse();
        roomValidator().validateRoomsList(roomResponses);
        logger.info("Rooms list validation passed. Number of rooms: {}", roomResponses.size());
    }

    @Then("the response should contain {int} rooms")
    public void theResponseShouldContainRooms(int expectedCount) {
        List<RoomResponse> roomResponses = scenarioContext.getResponse().jsonPath().getList(".", RoomResponse.class);
        logger.info("Validating rooms count. Expected: {}, Actual: {}", expectedCount, roomResponses.size());
        attachResponse();
        roomValidator().validateRoomsCount(roomResponses, expectedCount);
        logger.info("Rooms count validation passed.");
    }

    @Then("the room should have the following details:")
    public void theRoomShouldHaveTheFollowingDetails(DataTable dataTable) {
        RoomResponse roomResponse = scenarioContext.getResponse().as(RoomResponse.class);
        assertNotNull(roomResponse, "Room should not be null");
        Map<String, String> expectedDetails = dataTable.asMaps(String.class, String.class)
                .stream().collect(Collectors.toMap(detail -> detail.get("field"),
                        detail -> detail.get("value")));
        logger.info("Validating room details. Room ID: {}", roomResponse.getId());
        GenericValidator.validateDetails(Collections.singletonList(roomResponse), "id", expectedDetails.get("id"), expectedDetails);
        logger.info("Room details validation passed. Room ID: {}", roomResponse.getId());
    }

    @Then("the room availability response should be:")
    public void theRoomAvailabilityResponseShouldBe(Map<String, String> expectedDetails) {
        RoomAvailabilityResponse roomAvailabilityResponse = (RoomAvailabilityResponse) scenarioContext.getContext().get("items");
        logger.info("Validating room availability response. Room ID: {}, Available: {}", roomAvailabilityResponse.getRoomId(), roomAvailabilityResponse.getAvailable());
        GenericValidator.validateDetails(Collections.singletonList(roomAvailabilityResponse), "roomId", expectedDetails.get("roomId"), expectedDetails);
        logger.info("Room availability response validation passed. Room ID: {}", roomAvailabilityResponse.getRoomId());
    }

}
