package com.alexu.cse223.labyrinth.api;

/**
 * @RestControllerAdvice: domain exceptions and bad request bodies -> ErrorDto (400/404/409).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public class ApiExceptionHandler {
    // TODO public API (see the diagram):
    //   404: GameNotFound, UnknownMaze
    //   400: IllegalMove, InvalidMaze, UnknownLevel, HttpMessageNotReadable, MethodArgumentNotValid
    //   409: GameFinished
}
