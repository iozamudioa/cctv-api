package mx.london18.cctv.domain.exception;

public class InvalidNotifierExpressionException extends RuntimeException {

    private final String property;
    private final String expression;

    public InvalidNotifierExpressionException(String property, String expression, String message) {

        super("Invalid SpEL expression '%s': %s".formatted(property, message));

        this.property = property;
        this.expression = expression;
    }

    public InvalidNotifierExpressionException(String message, Throwable cause) {

        super("Invalid SpEL expression: " + message, cause);

        this.property = null;
        this.expression = null;
    }

    public String property() {
        return property;
    }

    public String expression() {
        return expression;
    }

}
