package com.linkedin.userservice.exception;

import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsResourceNotFoundTo404() {
        ResponseEntity<ApiError> response = handler.handleResourceNotFoundException(
                new ResourceNotFoundException("missing"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("missing", response.getBody().getMessage());
        assertEquals("ResourceNotFoundException", response.getBody().getError());
    }

    @Test
    void mapsBadRequestTo400() {
        ResponseEntity<ApiError> response = handler.handleBadRequestException(
                new BadRequestException("bad request"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("bad request", response.getBody().getMessage());
        assertEquals("BadRequestException", response.getBody().getError());
    }

    @Test
    void mapsRuntimeExceptionTo500() {
        ResponseEntity<ApiError> response = handler.handleRuntimeException(
                new RuntimeException("failed"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("failed", response.getBody().getMessage());
        assertEquals("RuntimeException", response.getBody().getError());
    }
}
