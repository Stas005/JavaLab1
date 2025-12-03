package exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

@DisplayName("InvalidDataException Tests")
public class InvalidDataExceptionTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create exception with message only")
        void testConstructorWithMessage() {
            String message = "Test error message";
            InvalidDataException exception = new InvalidDataException(message);
            
            assertEquals(message, exception.getMessage());
            assertNull(exception.getFieldName());
            assertNull(exception.getInvalidValue());
        }

        @Test
        @DisplayName("Should create exception with message and field info")
        void testConstructorWithMessageAndFieldInfo() {
            String message = "Invalid data";
            String fieldName = "email";
            String invalidValue = "invalid-email";
            
            InvalidDataException exception = new InvalidDataException(message, fieldName, invalidValue);
            
            assertEquals(message, exception.getMessage());
            assertEquals(fieldName, exception.getFieldName());
            assertEquals(invalidValue, exception.getInvalidValue());
        }

        @Test
        @DisplayName("Should create exception with message and cause")
        void testConstructorWithMessageAndCause() {
            String message = "Test error";
            Throwable cause = new RuntimeException("Root cause");
            
            InvalidDataException exception = new InvalidDataException(message, cause);
            
            assertEquals(message, exception.getMessage());
            assertEquals(cause, exception.getCause());
            assertNull(exception.getFieldName());
            assertNull(exception.getInvalidValue());
        }

        @Test
        @DisplayName("Should create exception with cause only")
        void testConstructorWithCause() {
            Throwable cause = new RuntimeException("Root cause");
            
            InvalidDataException exception = new InvalidDataException(cause);
            
            assertEquals(cause, exception.getCause());
            assertNull(exception.getFieldName());
            assertNull(exception.getInvalidValue());
        }

        @Test
        @DisplayName("Should create exception with multiple errors map")
        void testConstructorWithErrorsMap() {
            Map<String, String> errors = new HashMap<>();
            errors.put("name", "cannot be empty");
            errors.put("age", "must be > 0");
            errors.put("email", "must be a valid email");
            
            InvalidDataException exception = new InvalidDataException(errors);
            
            assertTrue(exception.hasErrors());
            assertEquals(3, exception.getErrors().size());
            assertEquals("cannot be empty", exception.getErrors().get("name"));
            assertEquals("must be > 0", exception.getErrors().get("age"));
            assertEquals("must be a valid email", exception.getErrors().get("email"));
            assertTrue(exception.getMessage().contains("name: cannot be empty"));
            assertTrue(exception.getMessage().contains("age: must be > 0"));
            assertTrue(exception.getMessage().contains("email: must be a valid email"));
        }

        @Test
        @DisplayName("Should create exception with message and errors map")
        void testConstructorWithMessageAndErrorsMap() {
            Map<String, String> errors = new HashMap<>();
            errors.put("field1", "error1");
            errors.put("field2", "error2");
            String message = "Validation failed";
            
            InvalidDataException exception = new InvalidDataException(message, errors);
            
            assertEquals(message, exception.getMessage());
            assertTrue(exception.hasErrors());
            assertEquals(2, exception.getErrors().size());
        }

        @Test
        @DisplayName("Should handle empty errors map")
        void testConstructorWithEmptyErrorsMap() {
            Map<String, String> errors = new HashMap<>();
            InvalidDataException exception = new InvalidDataException(errors);
            
            assertFalse(exception.hasErrors());
            assertTrue(exception.getMessage().contains("Validation failed"));
        }
    }

    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {

        @Test
        @DisplayName("Should return correct field name")
        void testGetFieldName() {
            String fieldName = "email";
            InvalidDataException exception = new InvalidDataException("Error", fieldName, "invalid");
            assertEquals(fieldName, exception.getFieldName());
        }

        @Test
        @DisplayName("Should return correct invalid value")
        void testGetInvalidValue() {
            String invalidValue = "invalid-email";
            InvalidDataException exception = new InvalidDataException("Error", "email", invalidValue);
            assertEquals(invalidValue, exception.getInvalidValue());
        }

        @Test
        @DisplayName("Should return null for field name when not set")
        void testGetFieldNameWhenNull() {
            InvalidDataException exception = new InvalidDataException("Error");
            assertNull(exception.getFieldName());
        }

        @Test
        @DisplayName("Should return null for invalid value when not set")
        void testGetInvalidValueWhenNull() {
            InvalidDataException exception = new InvalidDataException("Error");
            assertNull(exception.getInvalidValue());
        }
    }

    @Nested
    @DisplayName("Multiple Errors Tests")
    class MultipleErrorsTests {

        @Test
        @DisplayName("Should add error using addError method")
        void testAddError() {
            InvalidDataException exception = new InvalidDataException("Initial error");
            exception.addError("field1", "error1");
            exception.addError("field2", "error2");
            
            assertTrue(exception.hasErrors());
            assertEquals(2, exception.getErrors().size());
            assertEquals("error1", exception.getErrors().get("field1"));
            assertEquals("error2", exception.getErrors().get("field2"));
        }

        @Test
        @DisplayName("Should format multiple errors correctly in toString")
        void testToStringWithMultipleErrors() {
            Map<String, String> errors = new HashMap<>();
            errors.put("name", "cannot be empty");
            errors.put("age", "must be > 0");
            
            InvalidDataException exception = new InvalidDataException(errors);
            String result = exception.toString();
            
            assertTrue(result.contains("name: cannot be empty"));
            assertTrue(result.contains("age: must be > 0"));
            assertTrue(result.contains("; ") || result.contains("name") && result.contains("age"));
        }

        @Test
        @DisplayName("Should return immutable copy of errors")
        void testGetErrorsReturnsImmutableCopy() {
            Map<String, String> originalErrors = new HashMap<>();
            originalErrors.put("field1", "error1");
            InvalidDataException exception = new InvalidDataException(originalErrors);
            
            Map<String, String> retrievedErrors = exception.getErrors();
            retrievedErrors.put("field2", "error2");
            
            assertEquals(1, exception.getErrors().size());
            assertFalse(exception.getErrors().containsKey("field2"));
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("Should include field info in toString when available")
        void testToStringWithFieldInfo() {
            String message = "Invalid data";
            String fieldName = "age";
            String invalidValue = "-5";
            
            InvalidDataException exception = new InvalidDataException(message, fieldName, invalidValue);
            String result = exception.toString();
            
            assertTrue(result.contains(message));
            assertTrue(result.contains("Field: " + fieldName));
            assertTrue(result.contains("Invalid Value: '" + invalidValue + "'"));
        }

        @Test
        @DisplayName("Should not include field info in toString when not available")
        void testToStringWithoutFieldInfo() {
            String message = "Simple error";
            InvalidDataException exception = new InvalidDataException(message);
            String result = exception.toString();
            
            assertTrue(result.contains(message));
            assertFalse(result.contains("Field:"));
            assertFalse(result.contains("Invalid Value:"));
        }

        @Test
        @DisplayName("Should include only field name when invalid value is null")
        void testToStringWithFieldNameOnly() {
            String message = "Invalid data";
            String fieldName = "name";
            
            InvalidDataException exception = new InvalidDataException(message, fieldName, null);
            String result = exception.toString();
            
            assertTrue(result.contains(message));
            assertTrue(result.contains("Field: " + fieldName));
            assertFalse(result.contains("Invalid Value:"));
        }

        @ParameterizedTest
        @CsvSource({
            "Error message, email, invalid@",
            "Validation failed, age, -5",
            "Invalid input, name, ''"
        })
        @DisplayName("Should format toString correctly with various inputs")
        void testToStringWithVariousInputs(String message, String fieldName, String invalidValue) {
            InvalidDataException exception = new InvalidDataException(message, fieldName, invalidValue);
            String result = exception.toString();
            
            assertTrue(result.contains(message));
            assertTrue(result.contains("Field: " + fieldName));
            assertTrue(result.contains("Invalid Value: '" + invalidValue + "'"));
        }

        @Test
        @DisplayName("Should format multiple errors in toString when errors map is used")
        void testToStringWithErrorsMap() {
            Map<String, String> errors = new HashMap<>();
            errors.put("firstName", "cannot be empty");
            errors.put("lastName", "cannot be empty");
            errors.put("email", "must be a valid email");
            
            InvalidDataException exception = new InvalidDataException(errors);
            String result = exception.toString();
            
            assertTrue(result.contains("firstName: cannot be empty"));
            assertTrue(result.contains("lastName: cannot be empty"));
            assertTrue(result.contains("email: must be a valid email"));
        }
    }
}
