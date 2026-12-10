package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param state the game state after the turn
 * @param events every event of the turn, in publish order
 * @param hud the HUD after the turn
 */
public record TurnResultDto(GameStateDto state, List<EventDto> events, HudDto hud) {
}
