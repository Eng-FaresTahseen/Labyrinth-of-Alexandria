package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.ErrorDto;
import com.alexu.cse223.labyrinth.domain.model.GameFinishedException;
import com.alexu.cse223.labyrinth.domain.model.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.model.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.UnknownLevelException;
import com.alexu.cse223.labyrinth.domain.model.UnknownMazeException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Clock;

/**
 * Maps every exception to a structured {@link ErrorDto}; the client never sees a stack trace.
 * 404: unknown game or maze · 400: illegal move, unknown level, invalid maze, bad body · 409: game over.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private final Clock clock;

    /**
     * Creates the component with its collaborators.
     *
     * @param clock time source for {@code ErrorDto.timestamp}
     */
    public ApiExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    /**
     * Maps an unknown game or maze to 404 Not Found.
     *
     * @param e       unknown game or maze
     * @param request the failed request
     * @return 404 + ErrorDto
     */
    @ExceptionHandler({GameNotFoundException.class, UnknownMazeException.class})
    public ResponseEntity<ErrorDto> notFound(RuntimeException e, HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    /**
     * Maps a rejected move, unknown level, invalid maze or missing field to 400 Bad Request.
     *
     * @param e       illegal move, unknown level, invalid maze, or a missing field
     * @param request the failed request
     * @return 400 + ErrorDto
     */
    @ExceptionHandler({IllegalMoveException.class, UnknownLevelException.class, InvalidMazeException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ErrorDto> badRequest(RuntimeException e, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    /**
     * Unparsable JSON, e.g. {@code {"direction": "UPP"}}.
     *
     * @param e       Jackson failure
     * @param request the failed request
     * @return 400 + ErrorDto
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> unreadable(HttpMessageNotReadableException e, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "Malformed request body", request);
    }

    /**
     * Bean-validation failure (only if {@code @Valid} is used on a request body).
     *
     * @param e       validation failure
     * @param request the failed request
     * @return 400 + ErrorDto
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> invalid(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage())
                .findFirst().orElse("Invalid request");
        return error(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Maps a move on a finished game to 409 Conflict.
     *
     * @param e       move on a game that is already won or lost
     * @param request the failed request
     * @return 409 + ErrorDto
     */
    @ExceptionHandler(GameFinishedException.class)
    public ResponseEntity<ErrorDto> conflict(GameFinishedException e, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, e.getMessage(), request);
    }

    private ResponseEntity<ErrorDto> error(HttpStatus status, String message, HttpServletRequest request) {
        ErrorDto body = new ErrorDto(clock.instant(), status.value(), status.getReasonPhrase(),
                message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
