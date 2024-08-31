package dev.gyongyosi.dbm.main.exception;

public class AnnotationException extends Exception {
    public AnnotationException(String errorMessage) {
        super(errorMessage);
    }

    public AnnotationException(String errorMessage, Throwable cause) {
        super(errorMessage, cause);
    }
}
