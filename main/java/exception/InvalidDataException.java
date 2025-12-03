package exception;

import java.util.HashMap;
import java.util.Map;

public class InvalidDataException extends Exception {
    private final String fieldName;
    private final String invalidValue;
    private final Map<String, String> errors;

    public InvalidDataException(String message) {
        super(message);
        this.fieldName = null;
        this.invalidValue = null;
        this.errors = new HashMap<>();
    }
    
    public InvalidDataException(String message, String fieldName, String invalidValue) {
        super(message);
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;
        this.errors = new HashMap<>();
        if (fieldName != null) {
            this.errors.put(fieldName, message != null ? message : "Invalid value");
        }
    }
    
    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
        this.fieldName = null;
        this.invalidValue = null;
        this.errors = new HashMap<>();
    }
    
    public InvalidDataException(Throwable cause) {
        super(cause);
        this.fieldName = null;
        this.invalidValue = null;
        this.errors = new HashMap<>();
    }
    
    public InvalidDataException(Map<String, String> errors) {
        super(formatErrors(errors));
        this.fieldName = null;
        this.invalidValue = null;
        this.errors = errors != null ? new HashMap<>(errors) : new HashMap<>();
    }
    
    public InvalidDataException(String message, Map<String, String> errors) {
        super(message != null ? message : formatErrors(errors));
        this.fieldName = null;
        this.invalidValue = null;
        this.errors = errors != null ? new HashMap<>(errors) : new HashMap<>();
    }
    
    public void addError(String field, String message) {
        if (field != null && message != null) {
            this.errors.put(field, message);
        }
    }
    
    public Map<String, String> getErrors() {
        return new HashMap<>(errors);
    }
    
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public String getInvalidValue() {
        return invalidValue;
    }
    
    private static String formatErrors(Map<String, String> errors) {
        if (errors == null || errors.isEmpty()) {
            return "Validation failed";
        }
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : errors.entrySet()) {
            if (!first) {
                sb.append("; ");
            }
            sb.append(entry.getKey()).append(": ").append(entry.getValue());
            first = false;
        }
        return sb.toString();
    }
    
    @Override
    public String toString() {
        if (!errors.isEmpty()) {
            return formatErrors(errors);
        }
        StringBuilder sb = new StringBuilder(super.toString());
        if (fieldName != null) {
            sb.append(" [Field: ").append(fieldName);
            if (invalidValue != null) {
                sb.append(", Invalid Value: '").append(invalidValue).append("'");
            }
            sb.append("]");
        }
        return sb.toString();
    }
}
