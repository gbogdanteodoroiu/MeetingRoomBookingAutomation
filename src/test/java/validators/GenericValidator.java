package validators;

import org.assertj.core.api.SoftAssertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class GenericValidator {
    private static final Logger logger = LoggerFactory.getLogger(GenericValidator.class);
    private static final String NON_NULL = "non-null";
    private static final String NON_EMPTY = "non-empty";
    private static final String POSITIVE = "positive";

    public static <T> void validateEach(List<T> objects, Map<String, String> validations) {
        assertNotNull(objects, "Object list should not be null");
        assertFalse(objects.isEmpty(), "Object list should not be empty");
        assertNotNull(validations, "Validations map should not be null");
        objects.forEach(object -> {
            assertNotNull(object, "Object should not be null");
            validations.forEach((field, rule) -> validateValue(getFieldValue(object, field), field, rule));
        });
    }

    public static <T> void validateDetails(List<T> objects, String idField, Object expectedId, Map<String, String> expectedDetails) {
        assertNotNull(objects, "Object list should not be null");
        assertFalse(objects.isEmpty(), "Object list should not be empty");
        assertNotNull(expectedDetails, "Expected details should not be null");
        T actualObject = objects.stream()
                .filter(object -> Objects.equals(String.valueOf(getFieldValue(object, idField)), String.valueOf(expectedId)))
                .findFirst()
                .orElse(null);
        assertNotNull(actualObject, "Object with ID " + expectedId + " was not found");
        SoftAssertions softAssertions = new SoftAssertions();
        expectedDetails.forEach((field, expectedValue) -> softAssertions.assertThat(String.valueOf(getFieldValue(actualObject, field))).as("Field: " + field).isEqualTo(expectedValue));
        softAssertions.assertAll();
    }

    private static Object getFieldValue(Object object, String fieldName) {
        try {
            Field field = getField(object.getClass(), fieldName);
            field.setAccessible(true);
            return field.get(object);
        } catch (IllegalAccessException e) {
            fail("Cannot access field '" + fieldName + "' in " + object.getClass().getSimpleName());
            return null;
        }
    }

    private static void validateValue(Object value, String fieldName, String rule) {
        String message = String.format("Field '%s'", fieldName);
        String validationRule = rule.toLowerCase().trim();
        logger.debug("Validating {} using rule '{}'. Actual value: {}", message, validationRule, value);
        switch (validationRule) {
            case NON_NULL:
                assertNotNull(value, message + " should not be null");
                break;
            case NON_EMPTY:
                assertNotNull(value, message + " should not be null");
                assertFalse(value.toString().trim().isEmpty(), message + " should not be empty");
                break;
            case POSITIVE:
                assertNotNull(value, message + " should not be null");
                assertTrue(((Number) value).doubleValue() > 0, message + " should be positive. Actual value: " + value);
                break;
            default:
                fail("Unsupported validation rule: " + rule);
        }
        logger.debug("Validation passed for {}", message);
    }

    private static Field getField(Class<?> clazz, String fieldName) {
        Class<?> currentClass = clazz;
        while (currentClass != null) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                currentClass = currentClass.getSuperclass();
            }
        }
        throw new IllegalArgumentException(
                "Field '" + fieldName + "' not found in " + clazz.getSimpleName());
    }

}
