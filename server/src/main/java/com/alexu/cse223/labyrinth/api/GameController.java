package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.MoveRequest;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequest;
import com.alexu.cse223.labyrinth.api.dto.TurnResultDto;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * REST endpoints of a game. Talks only to {@link GameFacade} and returns only DTOs;
 * every error is turned into an {@code ErrorDto} by {@link ApiExceptionHandler}.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameFacade facade;
    private final DtoMapper mapper;

    /**
     * Creates a new {@code GameController}.
     *
     * @param facade the domain facade
     * @param mapper DTO assembler
     */
    public GameController(GameFacade facade, DtoMapper mapper) {
        this.facade = facade;
        this.mapper = mapper;
    }

    /**
     * POST /api/games
     *
     * @param request player name, maze id, level id, optional seed
     * @return 201 Created, {@code Location: /api/games/{id}}, and the new game state
     */
    @PostMapping
    public ResponseEntity<GameStateDto> start(@RequestBody StartGameRequest request) {
        GameStateDto state = mapper.toDto(facade.startGame(mapper.toCommand(request)));
        return ResponseEntity.created(URI.create("/api/games/" + state.gameId())).body(state);
    }

    /**
     * GET /api/games/{id}
     *
     * @param id game id
     * @return 200 and the game state
     */
    @GetMapping("/{id}")
    public GameStateDto get(@PathVariable("id") String id) {
        return mapper.toDto(facade.getGame(id));
    }

    /**
     * POST /api/games/{id}/moves
     *
     * @param id      game id
     * @param request {@code {"direction": "UP|DOWN|LEFT|RIGHT"}}
     * @return 200, the new state, the events of the turn and the HUD after the turn
     */
    @PostMapping("/{id}/moves")
    public TurnResultDto move(@PathVariable("id") String id, @RequestBody MoveRequest request) {
        if (request == null || request.direction() == null) {
            throw new IllegalArgumentException("direction is required (UP, DOWN, LEFT or RIGHT)");
        }
        // Java evaluates arguments left to right: the move is played first, then the HUD is read.
        return mapper.toDto(facade.move(id, request.direction()), facade.getHud(id));
    }

    /**
     * GET /api/games/{id}/hud
     *
     * @param id game id
     * @return 200 and the HUD
     */
    @GetMapping("/{id}/hud")
    public HudDto hud(@PathVariable("id") String id) {
        return mapper.toDto(facade.getHud(id));
    }

    /**
     * POST /api/games/{id}/restart
     *
     * @param id game id
     * @return 200 and the restarted game state (same id)
     */
    @PostMapping("/{id}/restart")
    public GameStateDto restart(@PathVariable("id") String id) {
        return mapper.toDto(facade.restart(id));
    }

    /**
     * DELETE /api/games/{id}
     *
     * @param id game id
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        facade.deleteGame(id);
        return ResponseEntity.noContent().build();
    }
}
