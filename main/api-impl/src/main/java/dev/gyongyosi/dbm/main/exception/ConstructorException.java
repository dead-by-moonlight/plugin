package dev.gyongyosi.dbm.main.exception;

/**
 * Thrown when a plugin tries to add a class to Dead by Moonlight whose constructor is not valid.
 * This usually means that the constructor parameters do not match the specification, or the class or its constructor is not accessible.
 */
public class ConstructorException extends Exception {

    public ConstructorException(String errorMessage, Throwable cause) {
        super(errorMessage, cause);
    }
}
