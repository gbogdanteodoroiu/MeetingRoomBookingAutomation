package hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import steps.reset.ResetSteps;

public class Hooks {

    private final ResetSteps resetSteps;
    private static final Logger logger = LoggerFactory.getLogger(Hooks.class);

    public Hooks(ResetSteps resetSteps) {
        this.resetSteps = resetSteps;
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        logger.info("STARTING SCENARIO: {}", scenario.getName());
        logger.info("SCENARIO ID: {}", scenario.getId());
    }

    @After
    public void afterScenario(Scenario scenario) {
        resetSteps.theApplicationStateIsReset();
        logger.info("FINISHED SCENARIO: {}", scenario.getName());
        logger.info("STATUS: {}", scenario.getStatus());
        String logs = "Scenario: " + scenario.getName() + "\n" + "Status: " + scenario.getStatus() + "\n" + "Scenario ID: " + scenario.getId();
        Allure.addAttachment("Scenario Execution Logs", "text/plain", logs, ".txt");
    }
}
