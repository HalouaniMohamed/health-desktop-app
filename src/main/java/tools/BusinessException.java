package tools;

/**
 * A rule of the application was not respected, for example "no more stock".
 * The message is written for the user.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
