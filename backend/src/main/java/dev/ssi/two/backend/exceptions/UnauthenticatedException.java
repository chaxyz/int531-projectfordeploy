package dev.ssi.two.backend.exceptions;

public class UnauthenticatedException extends NotFoundException {
    public UnauthenticatedException(String message) {
        super(message);
    }
}
