package apiRequest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static io.restassured.RestAssured.given;

public abstract class ApiRequestHelper {

    private static final Logger logger = LoggerFactory.getLogger(ApiRequestHelper.class);

    public static Response sendRequestWithParameters(String method, String endpoint, Map<String, String> parameters) {
        logger.info("Preparing {} request to: {}", method, endpoint);
        logger.info("Request parameters: {}", parameters);
        RequestSpecification request = given().accept(ContentType.JSON);
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (endpoint.contains("{" + key + "}")) {
                endpoint = endpoint.replace("{" + key + "}", value);
                logger.info("Resolved path parameter: {} = {}", key, value);
            } else {
                request.queryParam(key, value);
                logger.info("Added query parameter: {} = {}", key, value);
            }
        }
        logger.info("Executing {} request to: {}", method, endpoint);
        Response response = request.when().request(method.toUpperCase(), endpoint);
        logger.info("{} request completed. HTTP Status: {}", method, response.getStatusCode());
        logger.debug("Response body:\n{}", response.asPrettyString());
        return response;
    }
}
