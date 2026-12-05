package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Score;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventBusTest {

    private static final Position A = new Position(1, 1);
    private static final Position B = new Position(2, 1);

    private static List<GameEvent> oneOfEachType() {
        return List.of(
                new GameStarted("g", 0, 3, A, List.of(B), "easy"),
                new HeroMoved("g", 1, A, B),
                new LifeLost("g", 1, LossCause.ENEMY, 2, A),
                new GemCollected("g", 2, 4, 1),
                new GemSpawned("g", 2, B),
                new TeleportedThroughLoophole("g", 3, A, B),
                new TurnCompleted("g", 3),
                new GameEnded("g", 4, GameStatus.WON, new Score(1, 4, 3, Duration.ofSeconds(5))),
                new GameDeleted("g", 4));
    }

    @Test
    void listener_receivesEveryEventType_inPublishOrder() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.register(received::add);

        List<GameEvent> events = oneOfEachType();
        events.forEach(bus::publish);

        assertEquals(9, received.size());
        assertEquals(events, received);
        assertInstanceOf(GameStarted.class, received.get(0));
        assertInstanceOf(GameDeleted.class, received.get(8));
    }

    @Test
    void everyListener_receivesTheEvent_inRegistrationOrder() {
        EventBus bus = new EventBus();
        List<String> order = new ArrayList<>();
        bus.register(e -> order.add("first"));
        bus.register(e -> order.add("second"));

        bus.publish(new TurnCompleted("g", 1));

        assertEquals(List.of("first", "second"), order);
    }

    @Test
    void unregister_stopsDelivery() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener listener = received::add;
        bus.register(listener);
        bus.publish(new TurnCompleted("g", 1));

        bus.unregister(listener);
        bus.publish(new TurnCompleted("g", 2));

        assertEquals(1, received.size());
    }

    @Test
    void unregister_unknownListener_isHarmless() {
        EventBus bus = new EventBus();
        assertDoesNotThrow(() -> bus.unregister(e -> { }));
    }

    @Test
    void registeringTwice_deliversOnce() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener listener = received::add;
        bus.register(listener);
        bus.register(listener);

        bus.publish(new TurnCompleted("g", 1));

        assertEquals(1, received.size());
    }

    @Test
    void publishWithNoListeners_doesNothing() {
        assertDoesNotThrow(() -> new EventBus().publish(new TurnCompleted("g", 1)));
    }

    @Test
    void listenerMayUnregisterItself_whileBeingCalled() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener[] self = new GameEventListener[1];
        self[0] = e -> {
            received.add(e);
            bus.unregister(self[0]);
        };
        bus.register(self[0]);

        bus.publish(new TurnCompleted("g", 1));
        bus.publish(new TurnCompleted("g", 2));

        assertEquals(1, received.size());
    }

    @Test
    void nullArguments_areRejected() {
        EventBus bus = new EventBus();
        assertThrows(NullPointerException.class, () -> bus.register(null));
        assertThrows(NullPointerException.class, () -> bus.publish(null));
    }
}
