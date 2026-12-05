package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GameEventListener;

/**
 * Observer + adapter: turns events into HUD state per game (ConcurrentHashMap). Compass: D14.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 08</p>
 */
public class HudProjector implements GameEventListener {

    @Override
    public void onEvent(GameEvent event) {
        throw new UnsupportedOperationException("TODO");
    }

    // TODO: public HudSnapshot snapshot(String gameId)
}
