package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.adapter.HudProjector;
import com.alexu.cse223.labyrinth.domain.creation.GameSessionBuilder;
import com.alexu.cse223.labyrinth.domain.creation.MazeCatalogue;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.TurnResult;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import com.alexu.cse223.labyrinth.domain.model.UnknownLevelException;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.strategy.StrategyRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Mockito only, no Spring. The builder is mocked through the facade's test constructor.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 10</p>
 */
class GameFacadeTest {

    private GameRepository games;
    private GameEngine engine;
    private HudProjector hud;
    private GameSessionBuilder builder;
    private GameFacade facade;

    private final GameSession session = mock(GameSession.class);
    private final GameSnapshot snapshot = mock(GameSnapshot.class);

    @BeforeEach
    void setUp() {
        games = mock(GameRepository.class);
        engine = mock(GameEngine.class);
        hud = mock(HudProjector.class);
        builder = mock(GameSessionBuilder.class, RETURNS_SELF); // fluent methods return the builder
        facade = new GameFacade(games, mock(MazeCatalogue.class), mock(StrategyRegistry.class), engine, hud,
                () -> builder, 0.15, 3);
        when(session.id()).thenReturn("g1");
    }

    @Test
    void start_buildsThenSavesThenBegins() {
        when(builder.build()).thenReturn(session);
        when(engine.begin(session)).thenReturn(snapshot);

        GameSnapshot result = facade.startGame(new StartGameCommand("Fares", "upper-gallery", "easy", 42L));

        assertThat(result).isSameAs(snapshot);
        InOrder order = inOrder(builder, games, engine);
        order.verify(builder).build();
        order.verify(games).save(session);
        order.verify(engine).begin(session);
        verify(builder).seed(42L);
        verify(builder).gemRate(0.15, 3);
    }

    @Test
    void start_withoutSeed_doesNotCallSeed() {
        when(builder.build()).thenReturn(session);

        facade.startGame(new StartGameCommand("Fares", "upper-gallery", "easy", null));

        verify(builder, never()).seed(anyLong());
    }

    @Test
    void start_buildFails_nothingSaved() {
        when(builder.build()).thenThrow(new UnknownLevelException("nightmare"));

        assertThatThrownBy(() -> facade.startGame(new StartGameCommand("Fares", "upper-gallery", "nightmare", null)))
                .isInstanceOf(UnknownLevelException.class);
        verify(games, never()).save(any());
        verify(engine, never()).begin(any());
    }

    @Test
    void unknownId_throwsGameNotFound_forEveryUseCase() {
        when(games.find("nope")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facade.getGame("nope")).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.move("nope", Direction.UP)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.getHud("nope")).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.restart("nope")).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.deleteGame("nope")).isInstanceOf(GameNotFoundException.class);
        verify(engine, never()).discard(any());
    }

    @Test
    void move_delegatesToEngine() {
        TurnResult turn = new TurnResult(snapshot, List.of());
        when(games.find("g1")).thenReturn(Optional.of(session));
        when(engine.playTurn(session, Direction.RIGHT)).thenReturn(turn);

        assertThat(facade.move("g1", Direction.RIGHT)).isSameAs(turn);
    }

    @Test
    void restart_keepsId_savesAndBegins() {
        GameSession fresh = mock(GameSession.class);
        when(fresh.id()).thenReturn("g1");
        when(games.find("g1")).thenReturn(Optional.of(session));
        when(builder.restartOf(session)).thenReturn(fresh);
        when(engine.begin(fresh)).thenReturn(snapshot);

        assertThat(facade.restart("g1")).isSameAs(snapshot);

        assertThat(fresh.id()).isEqualTo(session.id());
        InOrder order = inOrder(games, engine);
        order.verify(games).save(fresh);
        order.verify(engine).begin(fresh);
    }

    @Test
    void delete_removesThenDiscards() {
        when(games.find("g1")).thenReturn(Optional.of(session));

        facade.deleteGame("g1");

        InOrder order = inOrder(games, engine);
        order.verify(games).remove("g1");
        order.verify(engine).discard("g1");
    }

    @Test
    void getHud_readsProjector() {
        when(games.find("g1")).thenReturn(Optional.of(session));

        facade.getHud("g1");

        verify(hud).snapshot("g1");
    }
}
