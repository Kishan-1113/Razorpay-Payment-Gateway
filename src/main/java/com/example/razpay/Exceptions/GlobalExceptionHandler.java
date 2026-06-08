package com.example.razpay.Exceptions;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.razorpay.RazorpayException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
                        DataIntegrityViolationException ex) {

                ErrorResponse response = new ErrorResponse(
                                409,
                                "DUPLICATE_RESOURCE",
                                "A record with the same unique value already exists",
                                System.currentTimeMillis());

                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(response);
        }

        @ExceptionHandler(DataAccessException.class)
        public ResponseEntity<ErrorResponse> handleDatabaseError(
                        DataAccessException ex) {

                ErrorResponse response = new ErrorResponse(
                                500,
                                "DATABASE_ERROR",
                                "Database operation failed",
                                System.currentTimeMillis());

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(response);
        }

        @ExceptionHandler(RazorpayException.class)
        public ResponseEntity<ErrorResponse> handleRazorpay(
                        RazorpayException ex) {

                ErrorResponse response = new ErrorResponse(
                                502,
                                "RAZORPAY_ERROR",
                                ex.getMessage(),
                                System.currentTimeMillis());

                return ResponseEntity
                                .status(HttpStatus.BAD_GATEWAY)
                                .body(response);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArgument(
                        IllegalArgumentException ex) {

                ErrorResponse response = new ErrorResponse(
                                400,
                                "BAD_REQUEST",
                                ex.getMessage(),
                                System.currentTimeMillis());

                return ResponseEntity.badRequest()
                                .body(response);
        }

        @ExceptionHandler(UnauthorizedException.class)
        public ResponseEntity<ErrorResponse> handleUnauthorized(
                        UnauthorizedException ex) {

                ErrorResponse response = new ErrorResponse(
                                401,
                                "UNAUTHORIZED",
                                ex.getMessage(),
                                System.currentTimeMillis());

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(response);
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
                ErrorResponse response = new ErrorResponse(
                                404,
                                "ORDER NOT FOUND",
                                ex.getMessage(),
                                System.currentTimeMillis());

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(
                        Exception ex) {

                ex.printStackTrace();

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse(
                                                500,
                                                "INTERNAL_SERVER_ERROR",
                                                "Something went wrong",
                                                System.currentTimeMillis()));
        }

        public record ErrorResponse(
                        int status,
                        String error,
                        String message,
                        long timestamp) {
        }
}
