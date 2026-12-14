package validators;

import io.qameta.allure.Allure;
import models.RoomResponse;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Component
public class RoomValidator {

    public void validateRoomsList(List<RoomResponse> roomResponses) {
        attachRooms("Rooms list validation", roomResponses);
        assertNotNull(roomResponses, "Rooms list should not be null");
        assertFalse(roomResponses.isEmpty(), "Rooms list should not be empty");
        assertTrue(roomResponses.stream().allMatch(roomResponse -> roomResponse.getId() != null && roomResponse.getName() != null && roomResponse.getCapacity() != null && roomResponse.getLocation() != null), "Response contains invalid Room objects");
    }

    public void validateRoomsCount(List<RoomResponse> roomResponses, int expectedCount) {
        assertNotNull(roomResponses, "Rooms response should not be null");
        Allure.addAttachment("Rooms count validation", "text/plain", "Expected rooms: " + expectedCount + "\nActual rooms: " + roomResponses.size());
        assertEquals(expectedCount, roomResponses.size(), "Unexpected number of rooms returned");
    }

    private void attachRooms(String name, List<RoomResponse> roomResponses) {
        Allure.addAttachment(name, "text/plain", String.valueOf(roomResponses));
    }
}
