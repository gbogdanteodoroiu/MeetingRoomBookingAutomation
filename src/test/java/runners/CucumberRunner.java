package runners;


import org.junit.platform.suite.api.*;

import static io.cucumber.core.options.Constants.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameters({
        @ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "steps,hooks,configuration"),
        @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty,io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm")}
//        @ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "not @ignore")}
        )
public class CucumberRunner {

}