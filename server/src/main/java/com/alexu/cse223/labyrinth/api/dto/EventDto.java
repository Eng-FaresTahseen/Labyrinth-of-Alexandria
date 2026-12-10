package com.alexu.cse223.labyrinth.api.dto;

import java.util.Map;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param type the event class name, for example LifeLost
 * @param payload the event's own fields, including gameId and turn
 */
public record EventDto(String type, Map<String, Object> payload) {
}
