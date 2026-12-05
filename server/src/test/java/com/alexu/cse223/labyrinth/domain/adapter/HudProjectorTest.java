package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.events.GameDeleted;
import com.alexu.cse223.labyrinth.domain.events.GameStarted;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.LossCause;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.events.TurnCompleted;
import com.alexu.cse223.labyrinth.domain.model.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/**
 * Plain JUnit 5, no Spring. Events use the constructor order (gameId, turn, fields of diagram 08).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 08</p>
 */
@Disabled("Enable once Role 1 implements the event constructors and getters")
class HudProjectorTest {

    private static final String ID = "g1";
    private static final Position ENTRANCE = new Position(1, 1);

    private final HudProjector hud = new HudProjector();

    private void start(Position hero, List<Position> exits) {
        hud.onEvent(new GameStarted(ID, 0, 3, hero, exits, "easy"));
    }

    @Test
    void gameStarted_initialisesState() {
        start(ENTRANCE, List.of(new Position(5, 1)));

        HudSnapshot s = hud.snapshot(ID);

        assertThat(s.lives()).isEqualTo(3);
        assertThat(s.position()).isEqualTo(ENTRANCE);
        assertThat(s.turn()).isZero();
        assertThat(s.gemsCollected()).isZero();
        assertThat(s.levelId()).isEqualTo("easy");
    }

    @Test
    void gameStarted_again_overwritesState() { // restart keeps the same id (D22)
        start(ENTRANCE, List.of(new Position(5, 1)));
        hud.onEvent(new HeroMoved(ID, 1, ENTRANCE, new Position(2, 1)));
        hud.onEvent(new TurnCompleted(ID, 1));

        start(ENTRANCE, List.of(new Position(5, 1)));

        assertThat(hud.snapshot(ID).position()).isEqualTo(ENTRANCE);
        assertThat(hud.snapshot(ID).turn()).isZero();
    }

    @Test
    void heroMovedAndTurnCompleted_updatePositionAndTurn() {
        start(ENTRANCE, List.of(new Position(5, 1)));

        hud.onEvent(new HeroMoved(ID, 1, ENTRANCE, new Position(2, 1)));
        hud.onEvent(new TurnCompleted(ID, 1));

        assertThat(hud.snapshot(ID).position()).isEqualTo(new Position(2, 1));
        assertThat(hud.snapshot(ID).turn()).isEqualTo(1);
    }

    @Test
    void teleport_movesHeroToPartner() {
        start(ENTRANCE, List.of(new Position(5, 1)));

        hud.onEvent(new TeleportedThroughLoophole(ID, 1, new Position(2, 1), new Position(4, 4)));

        assertThat(hud.snapshot(ID).position()).isEqualTo(new Position(4, 4));
    }

    @Test
    void lifeLost_movesToRespawn() {
        start(ENTRANCE, List.of(new Position(5, 1)));
        hud.onEvent(new HeroMoved(ID, 1, ENTRANCE, new Position(2, 1)));

        hud.onEvent(new LifeLost(ID, 1, LossCause.ENEMY, 2, ENTRANCE));

        assertThat(hud.snapshot(ID).lives()).isEqualTo(2);
        assertThat(hud.snapshot(ID).position()).isEqualTo(ENTRANCE);
    }

    @Test
    void gemCollected_updatesLivesAndGems() {
        start(ENTRANCE, List.of(new Position(5, 1)));

        hud.onEvent(new GemCollected(ID, 1, 4, 1));

        assertThat(hud.snapshot(ID).lives()).isEqualTo(4);
        assertThat(hud.snapshot(ID).gemsCollected()).isEqualTo(1);
    }

    /** Hero at (5,5); exit placed straight N/E/S/W or on a diagonal. y grows downwards. */
    @ParameterizedTest(name = "exit ({0},{1}) -> {2} deg {3}")
    @CsvSource({
            "5, 0,   0, N",
            "9, 5,  90, E",
            "5, 9, 180, S",
            "0, 5, 270, W",
            "8, 2,  45, NE",
            "2, 8, 225, SW"
    })
    void compass_bearingAndCompass8(int ex, int ey, double degrees, String compass) {
        start(new Position(5, 5), List.of(new Position(ex, ey)));

        HudSnapshot s = hud.snapshot(ID);

        assertThat(s.bearingDegrees()).isCloseTo(degrees, within(1e-9));
        assertThat(s.compass8()).isEqualTo(compass);
    }

    @Test
    void compass_pointsToNearestExit_tieGoesToFirst() {
        // (5,0) and (5,10) are both 5 away from (5,5): the first one (north) wins.
        start(new Position(5, 5), List.of(new Position(5, 0), new Position(5, 10), new Position(9, 9)));
        assertThat(hud.snapshot(ID).compass8()).isEqualTo("N");

        hud.onEvent(new HeroMoved(ID, 1, new Position(5, 5), new Position(5, 6)));
        assertThat(hud.snapshot(ID).compass8()).isEqualTo("S"); // now (5,10) is nearer
    }

    @Test
    void gameDeleted_removesState() {
        start(ENTRANCE, List.of(new Position(5, 1)));

        hud.onEvent(new GameDeleted(ID, 0));

        assertThatThrownBy(() -> hud.snapshot(ID)).isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void unknownGame_throwsNotFound() {
        assertThatThrownBy(() -> hud.snapshot("nope")).isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void eventOfUnknownGame_isIgnored() {
        hud.onEvent(new HeroMoved("other", 1, ENTRANCE, new Position(2, 1)));

        assertThatThrownBy(() -> hud.snapshot("other")).isInstanceOf(GameNotFoundException.class);
    }
}
