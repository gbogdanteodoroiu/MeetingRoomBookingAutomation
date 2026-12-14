package configuration;

import io.cucumber.spring.ScenarioScope;
import io.restassured.response.Response;
import lombok.Getter;
import lombok.Setter;
import models.ReservationRequest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Component
@ScenarioScope
public class ScenarioContext {

    private Response response;
    private final Map<String, Object> context = new HashMap<>();
    private ReservationRequest reservationRequest;
}
