package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public record TurnResultDto(GameStateDto state, List<EventDto> events, HudDto hud) {
}
