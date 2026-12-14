package configuration;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class AppConfig {

    @Value("${apiBaseUrl}")
    private String apiBaseUrl;
    @Value("${environment}")
    private String environment;

}