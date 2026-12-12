package com.alexu.cse223.labyrinth.api.dto;

import java.util.Map;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public record EventDto(String type, Map<String, Object> payload) {
}
