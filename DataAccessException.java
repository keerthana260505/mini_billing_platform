public class DataAccessException extends RuntimeException { // "something went wrong in the database"
    public DataAccessException(String message, Throwable cause) {
        super(message + ": " + cause.getMessage(), cause); // keep the original error for debugging
    }
}
