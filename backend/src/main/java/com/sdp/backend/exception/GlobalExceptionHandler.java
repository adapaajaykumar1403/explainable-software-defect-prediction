
package com.sdp.backend.exception;

import com.sdp.backend.dto.error.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter
        .HttpMessageNotReadableException;

import org.springframework.web.bind
        .MethodArgumentNotValidException;

import org.springframework.web.bind.annotation
        .ExceptionHandler;

import org.springframework.web.bind.annotation
        .RestControllerAdvice;

import org.springframework.web.client
        .ResourceAccessException;

import org.springframework.web.client
        .RestClientResponseException;

import org.springframework.web.client
        .RestClientException;

import org.springframework.web.multipart
        .MaxUploadSizeExceededException;

import org.springframework.web.multipart
        .MultipartException;

import org.springframework.web.multipart.support
        .MissingServletRequestPartException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

import java.time.Instant;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String error,
            String message,
            HttpServletRequest request,
            Map<String, String> fieldErrors
    ) {

        ErrorResponse response =
                new ErrorResponse(
                        Instant.now().toString(),
                        status.value(),
                        error,
                        message,
                        request.getRequestURI(),
                        fieldErrors
                );

        return ResponseEntity
                .status(status)
                .body(response);
    }

    @ExceptionHandler(InvalidDatasetException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDataset(
            InvalidDatasetException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "INVALID_DATASET",
                exception.getMessage(),
                request,
                Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {

        Map<String, String> fieldErrors =
                new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> {

                    String message =
                            error.getDefaultMessage();

                    fieldErrors.putIfAbsent(
                            error.getField(),
                            message != null
                                    ? message
                                    : "Invalid value"
                    );
                });

        exception.getBindingResult()
                .getGlobalErrors()
                .forEach(error ->
                        fieldErrors.putIfAbsent(
                                error.getObjectName(),
                                error.getDefaultMessage() != null
                                        ? error.getDefaultMessage()
                                        : "Invalid request"
                        )
                );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                "Request validation failed",
                request,
                fieldErrors
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "INVALID_JSON",
                "Request body contains invalid JSON "
                        + "or incompatible data types",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> handleMissingFile(
            MissingServletRequestPartException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "MISSING_FILE",
                "Required multipart field is missing: "
                        + exception.getRequestPartName(),
                request,
                Map.of()
        );
    }


    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleLargeFile(
            MaxUploadSizeExceededException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "FILE_TOO_LARGE",
                "The uploaded file exceeds "
                        + "the configured upload limit",
                request,
                Map.of()
        );
    }


    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> handleMultipartError(
            MultipartException exception,
            HttpServletRequest request
    ) {

        logger.warn("Multipart request failed", exception);

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "INVALID_MULTIPART",
                "Unable to process multipart file upload",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponse> handleServiceUnavailable(
            ResourceAccessException exception,
            HttpServletRequest request
    ) {

        logger.warn(
                "ML service communication failed",
                exception
        );

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof SocketTimeoutException
                    || cause instanceof HttpTimeoutException) {

                return buildResponse(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "ML_SERVICE_TIMEOUT",
                        "The machine learning service "
                                + "did not respond in time",
                        request,
                        Map.of()
                );
            }

            cause = cause.getCause();
        }

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "ML_SERVICE_UNAVAILABLE",
                "Unable to communicate with "
                        + "the machine learning service",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ErrorResponse> handleMlResponseError(
            RestClientResponseException exception,
            HttpServletRequest request
    ) {

        int upstreamStatus =
                exception.getStatusCode().value();

        logger.warn(
                "ML service returned HTTP {}",
                upstreamStatus
        );

        if (upstreamStatus == 400
                || upstreamStatus == 422) {

            return buildResponse(
                    HttpStatus.BAD_REQUEST,
                    "ML_VALIDATION_FAILED",
                    "The machine learning service "
                            + "rejected the supplied metrics",
                    request,
                    Map.of()
            );
        }

        if (upstreamStatus == 503) {

            return buildResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "ML_SERVICE_UNAVAILABLE",
                    "The machine learning service "
                            + "is temporarily unavailable",
                    request,
                    Map.of()
            );
        }

        if (upstreamStatus == 504) {

            return buildResponse(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "ML_SERVICE_TIMEOUT",
                    "The machine learning service timed out",
                    request,
                    Map.of()
            );
        }

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "ML_SERVICE_ERROR",
                "The machine learning service "
                        + "returned an unexpected response",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ErrorResponse> handleMlClientError(
            RestClientException exception,
            HttpServletRequest request
    ) {

        logger.error(
                "Unexpected ML client error",
                exception
        );

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "ML_SERVICE_ERROR",
                "Unable to process the response "
                        + "from the machine learning service",
                request,
                Map.of()
        );
    }


    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "RESOURCE_NOT_FOUND",
                exception.getMessage(),
                request,
                Map.of()
        );
    }

    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<ErrorResponse> handleResourceConflict(
            ResourceConflictException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "RESOURCE_CONFLICT",
                exception.getMessage(),
                request,
                Map.of()
        );
    }

}