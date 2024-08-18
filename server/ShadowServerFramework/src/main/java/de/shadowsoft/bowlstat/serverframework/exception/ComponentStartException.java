package de.shadowsoft.bowlstat.serverframework.exception;

public class ComponentStartException extends Exception {
    public ComponentStartException() {
    }

    public ComponentStartException(String message) {
        super(message);
    }

    public ComponentStartException(String message, Throwable cause) {
        super(message, cause);
    }

    public ComponentStartException(Throwable cause) {
        super(cause);
    }

    public ComponentStartException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
