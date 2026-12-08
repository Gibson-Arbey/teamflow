package co.api.config;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;
import co.model.exception.InfrastructureException;
import co.model.authentication.exception.AuthenticationTokenGenerationException;
import jakarta.validation.ConstraintViolationException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class HandlerAdvice {

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(
            DomainException ex,
            HttpServletRequest request
    ) {
        return buildProblemDetail(
                ex.getCode(),
                ex.getErrorType(),
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(AuthenticationTokenGenerationException.class)
    public ProblemDetail handleAuthenticationTokenGenerationException(
            AuthenticationTokenGenerationException ex,
            HttpServletRequest request
    ) {
        log.error("Authentication token generation failed", ex);
        return buildProblemDetail(
                "TOKEN_GENERATION_FAILED",
                ErrorTypeEnum.INTERNAL_SERVER_ERROR,
                "Unable to complete authentication",
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Request validation failed");

        return buildProblemDetail(
                "INVALID_REQUEST",
                ErrorTypeEnum.VALIDATION,
                message,
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        String message = ex.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .orElse("Request validation failed");
        return buildProblemDetail("INVALID_REQUEST", ErrorTypeEnum.VALIDATION, message, request);
    }

    @ExceptionHandler(InfrastructureException.class)
    public ProblemDetail handleInfrastructureException(
            InfrastructureException ex,
            HttpServletRequest request
    ) {
        log.error("Infrastructure operation failed", ex);
        String message = switch (ex.getErrorType()) {
            case VALIDATION -> "Invalid file or storage request";
            case CONFLICT -> "The request conflicts with the current state";
            default -> "A required operation could not be completed";
        };
        return buildProblemDetail(ex.getCode(), ex.getErrorType(), message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableRequest(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        return buildProblemDetail(
                "INVALID_REQUEST",
                ErrorTypeEnum.VALIDATION,
                "Request body is invalid",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(
            Exception ex,
            HttpServletRequest request
    ) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error"
        );

        problemDetail.setTitle("INTERNAL_SERVER_ERROR");
        problemDetail.setProperty("path", request.getRequestURI());

        log.error("Internal error", ex);

        return problemDetail;
    }

    private ProblemDetail buildProblemDetail(
            String code,
            ErrorTypeEnum errorType,
            String message,
            HttpServletRequest request
    ) {

        HttpStatus status = getHttpStatus(errorType);

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(
                        status,
                        message
                );

        problemDetail.setTitle(errorType.name());
        problemDetail.setProperty("code", code);
        problemDetail.setProperty("path", request.getRequestURI());

        return problemDetail;
    }

    private HttpStatus getHttpStatus(ErrorTypeEnum errorType) {
        return switch (errorType) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case CONFLICT -> HttpStatus.CONFLICT;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case INTERNAL_SERVER_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
