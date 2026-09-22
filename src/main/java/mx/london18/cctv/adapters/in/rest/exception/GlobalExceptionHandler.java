package mx.london18.cctv.adapters.in.rest.exception;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.in.rest.response.ErrorResponse;
import mx.london18.cctv.adapters.in.rest.response.ValidationError;
import mx.london18.cctv.domain.exception.CameraNotFoundException;
import mx.london18.cctv.domain.exception.FlightNotFoundException;
import mx.london18.cctv.domain.exception.InvalidNotifierExpressionException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(CameraNotFoundException.class)
    public ErrorResponse handleCameraNotFoundException(CameraNotFoundException ex,
            HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(FlightNotFoundException.class)
    public ErrorResponse handleFlightNotFoundException(FlightNotFoundException ex,
            HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(InvalidNotifierExpressionException.class)
    public ErrorResponse handleInvalidSpel(InvalidNotifierExpressionException exception,
            HttpServletRequest request) {

        return error(HttpStatus.BAD_REQUEST, "INVALID_EXPRESSION", request.getRequestURI(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        List<ValidationError> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ValidationError(error.getField(), error.getDefaultMessage()))
                .toList();

        return error(HttpStatus.BAD_REQUEST, "Validation failed", request.getRequestURI(), details);
    }

    @ExceptionHandler(Exception.class)
    public ErrorResponse handleException(Exception ex, HttpServletRequest request) {

        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", request.getRequestURI(),
                null);
    }

    private ErrorResponse error(HttpStatus status, String message, String path,
            List<ValidationError> details) {

        return new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), message,
                path, details);
    }

}
