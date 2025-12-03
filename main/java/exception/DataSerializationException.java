package exception;

public class DataSerializationException extends RuntimeException {
    
    public DataSerializationException(String message) {
        super(message);
    }
    
    public DataSerializationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public DataSerializationException(Throwable cause) {
        super(cause);
    }
}