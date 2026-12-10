package dsa.common;

/**
 * Thrown when user-supplied text (an expression, a drawing or a tree definition)
 * cannot be understood. The message is written for the person who typed the input.
 */
public class InputFormatException extends Exception {

    private static final long serialVersionUID = 1L;

    public InputFormatException(String message) {
        super(message);
    }
}
