package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.LevelDto;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only catalogue used by the start screen.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
@RestController
@RequestMapping("/api")
public class CatalogueController {

    private final GameFacade facade;
    private final DtoMapper mapper;

    /**
     * @param facade the domain facade
     * @param mapper DTO assembler
     */
    public CatalogueController(GameFacade facade, DtoMapper mapper) {
        this.facade = facade;
        this.mapper = mapper;
    }

    /** @return 200 and every maze (id, name, width, height) */
    @GetMapping("/mazes")
    public List<MazeSummaryDto> mazes() {
        return facade.listMazes().stream().map(mapper::toDto).toList();
    }

    /** @return 200 and every level (id, display name, enemy count) */
    @GetMapping("/levels")
    public List<LevelDto> levels() {
        return facade.listLevels().stream().map(mapper::toDto).toList();
    }
}
