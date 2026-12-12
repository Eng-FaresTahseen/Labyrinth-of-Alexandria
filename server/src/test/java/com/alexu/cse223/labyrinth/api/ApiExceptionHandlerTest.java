package com.alexu.cse223.labyrinth.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.alexu.cse223.labyrinth.api.dto.ErrorDto;

/** Direct tests of the handler branches that no controller can trigger (no {@code @Valid} is used). */
class ApiExceptionHandlerTest {

    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");

    private final ApiExceptionHandler handler = new ApiExceptionHandler(Clock.fixed(NOW, ZoneOffset.UTC));
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/games");

    @Test
    void invalid_usesFirstFieldError() {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "request");
        result.addError(new FieldError("request", "mazeId", "must not be blank"));
        MethodArgumentNotValidException e = mock(MethodArgumentNotValidException.class);
        when(e.getBindingResult()).thenReturn(result);

        ResponseEntity<ErrorDto> response = handler.invalid(e, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("mazeId must not be blank", response.getBody().message());
        assertEquals("/api/games", response.getBody().path());
        assertEquals(NOW, response.getBody().timestamp());
    }

    @Test
    void invalid_withoutFieldErrors_usesGenericMessage() {
        MethodArgumentNotValidException e = mock(MethodArgumentNotValidException.class);
        when(e.getBindingResult()).thenReturn(new BeanPropertyBindingResult(new Object(), "request"));

        assertEquals("Invalid request", handler.invalid(e, request).getBody().message());
    }
}
