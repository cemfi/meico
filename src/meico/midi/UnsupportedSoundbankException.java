package meico.midi;

/**
 * Created by Axel Berndt on 19.09.2016.
 */
public class UnsupportedSoundbankException extends Exception {

    /**
     * Creates an exception describing an unsupported soundbank.
     * @param message the exception message.
     */
    public UnsupportedSoundbankException(String message) {
        super(message);
    }

    /**
     * Creates an exception describing an unsupported soundbank.
     * @param message the exception message.
     * @param throwable the underlying cause.
     */
    public UnsupportedSoundbankException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
