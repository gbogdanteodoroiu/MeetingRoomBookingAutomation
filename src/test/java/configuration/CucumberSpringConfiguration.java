package configuration;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;

@CucumberContextConfiguration
@ContextConfiguration(classes = SpringConfig.class)
@ComponentScan(basePackages = {
        "validators",
        "steps",
        "common",
        "configuration"
})
public class CucumberSpringConfiguration {
}