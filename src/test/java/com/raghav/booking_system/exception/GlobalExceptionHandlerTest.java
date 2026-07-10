package com.raghav.booking_system.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.PessimisticLockException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void handleAccessDeniedException_ShouldReturnForbidden() {

        AccessDeniedException ex =
                new AccessDeniedException("Access Denied");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleAccessDeniedException(ex);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Forbidden", response.getBody().get("error"));
        assertEquals("You are not authorized to access this resource",
                response.getBody().get("message"));
    }

    @Test
    void handleCustomException_ShouldReturnBadRequest() {

        CustomException ex =
                new CustomException("Slot already booked");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleCustomException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad Request", response.getBody().get("error"));
        assertEquals("Slot already booked",
                response.getBody().get("message"));
    }

    @Test
    void handleValidationException_ShouldReturnValidationErrors() {

        Dummy dummy = new Dummy();

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(dummy, "dummy");

        bindingResult.addError(
                new FieldError(
                        "dummy",
                        "name",
                        "Name is required"));

        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(
                        null,
                        bindingResult);

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleValidationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation Failed",
                response.getBody().get("error"));

        @SuppressWarnings("unchecked")
        Map<String, String> errors =
                (Map<String, String>) response.getBody().get("errors");

        assertEquals("Name is required", errors.get("name"));
    }

    @Test
    void handleCannotAcquireLockException_ShouldReturnConflict() {

        CannotAcquireLockException ex =
                new CannotAcquireLockException("Lock failed");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleLockException(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Booking Failed", response.getBody().get("error"));
        assertEquals("Another user is already booking this slot. Please try again.",
                response.getBody().get("message"));
    }

    @Test
    void handlePessimisticLockingFailureException_ShouldReturnConflict() {

        PessimisticLockingFailureException ex =
                new PessimisticLockingFailureException("Lock failed");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleLockException(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handlePessimisticLockException_ShouldReturnConflict() {

        PessimisticLockException ex =
                new PessimisticLockException("Lock failed");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleLockException(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleLockTimeoutException_ShouldReturnConflict() {

        LockTimeoutException ex =
                new LockTimeoutException("Timeout");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleLockException(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleTransactionSystemException_ShouldReturnConflict() {

        TransactionSystemException ex =
                new TransactionSystemException("Transaction failed");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleLockException(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleException_ShouldReturnInternalServerError() {

        Exception ex =
                new Exception("Something went wrong");

        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode());

        assertEquals("Internal Server Error",
                response.getBody().get("error"));

        assertEquals("Something went wrong",
                response.getBody().get("message"));
    }

    private static class Dummy {
        private String name;
    }
}