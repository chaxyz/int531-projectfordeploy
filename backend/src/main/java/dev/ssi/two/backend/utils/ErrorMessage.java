package dev.ssi.two.backend.utils;

import lombok.Getter;

@Getter
public enum ErrorMessage {
    UNAUTHENTICATED("Unauthenticated."),
    INVALID_PASSWORD("Invalid password."),
    USER_NOT_FOUND("User not found."),

    TOKEN_EXPIRED("Token expired."),
    TOKEN_INVALID("Token invalid."),

    ALREADY_IN_BOARD("User is already in the board."),
    NOT_IN_BOARD("User is not in the board."),
    BOARD_FORBIDDEN("An error occurred, you do not have permission to access this board."),
    INVALID_ACCESS_RIGHT("Invalid access right. (READ, WRITE)"),
    NOT_BOARD_PENDING("Board is not in pending state."),
    BOARD_NOT_FOUND("Board with the given ID not found."),
    BOARD_COLLABORATOR_NOT_FOUND("Board collaborator not found."),

    TASK_NOT_FOUND("Task with the given ID not found."),

    STATUS_NOT_FOUND("Status with the given ID not found."),
    STATUS_EXISTS("Status with the given name already exists."),
    STATUS_NOT_MODIFIABLE("Status is not modifiable."),
    STATUS_TASKS_EXIST("Status has tasks."),
    DEFAULT_STATUS_NOT_FOUND("Default status not found."),

    BAD_REQUEST("Bad request."),
    ;

    private final String message;

    ErrorMessage(String message) {
        this.message = message;
    }
}
