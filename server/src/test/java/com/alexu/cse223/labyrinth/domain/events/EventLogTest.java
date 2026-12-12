package com.alexu.cse223.labyrinth.domain.events;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventLogTest {

    @Test
    void keepsEventsPerGame_inPublishOrder() {
        EventLog log = new EventLog();
        GameEvent a1 = new TurnCompleted("a", 1);
        GameEvent b1 = new TurnCompleted("b", 1);
        GameEvent a2 = new TurnCompleted("a", 2);
        log.onEvent(a1);
        log.onEvent(b1);
        log.onEvent(a2);

        assertEquals(List.of(a1, a2), log.entries("a"));
        assertEquals(List.of(b1), log.entries("b"));
    }

    @Test
    void unknownGame_hasNoEntries() {
        assertTrue(new EventLog().entries("nope").isEmpty());
    }

    @Test
    void gameDeleted_dropsOnlyThatGamesHistory() {
        EventLog log = new EventLog();
        log.onEvent(new TurnCompleted("a", 1));
        log.onEvent(new TurnCompleted("b", 1));

        log.onEvent(new GameDeleted("a", 1));

        assertTrue(log.entries("a").isEmpty());
        assertEquals(1, log.entries("b").size());
    }

    @Test
    void returnedList_cannotBeModified() {
        EventLog log = new EventLog();
        log.onEvent(new TurnCompleted("a", 1));
        assertThrows(UnsupportedOperationException.class, () -> log.entries("a").clear());
    }

    @Test
    void returnedList_isASnapshot_laterEventsDoNotAppearInIt() {
        EventLog log = new EventLog();
        log.onEvent(new TurnCompleted("a", 1));
        List<GameEvent> before = log.entries("a");
        log.onEvent(new TurnCompleted("a", 2));
        assertEquals(1, before.size());
        assertEquals(2, log.entries("a").size());
    }

    @Test
    void worksAsAListenerOnTheBus() {
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.register(log);
        bus.publish(new TurnCompleted("a", 1));
        bus.publish(new GameDeleted("a", 1));
        assertTrue(log.entries("a").isEmpty());
    }
}
