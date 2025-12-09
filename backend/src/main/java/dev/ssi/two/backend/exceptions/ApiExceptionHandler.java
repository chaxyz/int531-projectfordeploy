package dev.ssi.two.backend.exceptions;

import dev.ssi.two.backend.dtos.exception.ErrorResponse;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MultipartException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            HandlerMethodValidationException e,
            WebRequest request
    ) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Validation error",
                request.getDescription(false)
        );

        e.getAllValidationResults().forEach(violation -> errorResponse.addValidationError(
                violation.getMethodParameter().getParameterName(),
                violation.getResolvableErrors().iterator().next().getDefaultMessage()
        ));

        return ResponseEntity.unprocessableEntity().body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e,
            WebRequest request
    ) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Validation error",
                request.getDescription(false)
        );

        e.getBindingResult().getFieldErrors().forEach(fieldError -> errorResponse.addValidationError(
                fieldError.getField(),
                fieldError.getDefaultMessage()
        ));

        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler({UsernameNotFoundException.class, BadCredentialsException.class, TokenExpiredException.class, TokenValidationException.class, AuthenticationException.class, UnauthenticatedException.class})
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(
            Exception e,
            WebRequest request
    ) {
        if (e instanceof BadCredentialsException) {
            return createErrorResponse(HttpStatus.UNAUTHORIZED, "Username or Password is incorrect", request);
        }

        return createErrorResponse(HttpStatus.UNAUTHORIZED, e.getMessage(), request);
    }

    @ExceptionHandler({ConflictException.class})
    public ResponseEntity<ErrorResponse> handleConflictException(
            Exception e,
            WebRequest request
    ) {
        return createErrorResponse(HttpStatus.CONFLICT, e.getMessage(), request);
    }

    @ExceptionHandler({NotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFoundException(
            Exception e,
            WebRequest request
    ) {
        return createErrorResponse(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    @ExceptionHandler({IllegalArgumentException.class, ExistsException.class, BadRequestException.class, FileStorageException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> handleBadRequestException(
            ExistsException e,
            WebRequest request
    ) {
        return createErrorResponse(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    @ExceptionHandler({ForbiddenException.class})
    public ResponseEntity<ErrorResponse> handleBoardException(
            Exception e,
            WebRequest request
    ) {
        return createErrorResponse(HttpStatus.FORBIDDEN, e.getMessage(), request);
    }

    @ExceptionHandler({Exception.class, SendMailException.class})
    public ResponseEntity<ErrorResponse> handleException(
            Exception e,
            WebRequest request
    ) {
        return createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), request);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<String> handleMultipartException(MultipartException ex) {
        return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body("File upload failed due to an error: " + ex.getMessage());
    }

    @ExceptionHandler({FileTooLargeException.class})
    public ResponseEntity<ErrorResponse> handleFileTooLargeException(
            Exception e,
            WebRequest request
    ) {
        return createErrorResponse(HttpStatus.PAYLOAD_TOO_LARGE, e.getMessage(), request);
    }

    private ResponseEntity<ErrorResponse> createErrorResponse(HttpStatus status, String message, WebRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message, request.getDescription(false)));
    }
}
