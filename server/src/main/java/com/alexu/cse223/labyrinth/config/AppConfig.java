package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.domain.adapter.HudProjector;
import com.alexu.cse223.labyrinth.domain.creation.DefaultInhabitantFactory;
import com.alexu.cse223.labyrinth.domain.creation.InhabitantFactory;
import com.alexu.cse223.labyrinth.domain.creation.MazeCatalogue;
import com.alexu.cse223.labyrinth.domain.engine.CellEffectResolver;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.events.EventLog;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.strategy.StrategyRegistry;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;
import java.util.List;

/**
 * Composition root: the only place that knows which concrete class plays which role.
 * The domain classes carry no Spring annotations (except {@code @Component} on the strategies),
 * so every domain test runs without a Spring context.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 10</p>
 */
@Configuration
public class AppConfig {

    /**
     * Returns UTC system clock; tests replace it with {@code Clock.fixed(..)}.
     *
     * @return UTC system clock; tests replace it with {@code Clock.fixed(..)}
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * GoF Singleton exposed as a bean: Spring does not create it, it only hands out the one instance.
     *
     * @return {@code GameRegistry.getInstance()}
     */
    @Bean
    public GameRegistry gameRegistry() {
        return GameRegistry.getInstance();
    }

    /**
     * Exposes the maze catalogue that the singleton registry owns.
     *
     * @param registry the game registry, which owns the catalogue
     * @return the maze catalogue owned by the registry
     */
    @Bean
    public MazeCatalogue mazeCatalogue(GameRegistry registry) {
        return registry.mazeCatalogue();
    }

    /**
     * Builds the level-to-strategy registry from every strategy bean, so a new level needs no change here.
     *
     * @param all every {@code @Component} strategy found by component scanning
     * @return registry of strategies keyed by level id
     */
    @Bean
    public StrategyRegistry strategyRegistry(List<EnemyMovementStrategy> all) {
        return new StrategyRegistry(all);
    }

    /**
     * Returns the factory that creates enemies and gems.
     *
     * @return the factory that creates enemies and gems
     */
    @Bean
    public InhabitantFactory inhabitantFactory() {
        return new DefaultInhabitantFactory();
    }

    /**
     * Returns HUD observer.
     *
     * @return HUD observer
     */
    @Bean
    public HudProjector hudProjector() {
        return new HudProjector();
    }

    /**
     * Returns event history observer.
     *
     * @return event history observer
     */
    @Bean
    public EventLog eventLog() {
        return new EventLog();
    }

    /**
     * Observer wiring: the engine only knows the bus; the listeners are attached here.
     *
     * @param hud HUD observer
     * @param log event history observer
     * @return the event bus with both observers registered
     */
    @Bean
    public EventBus eventBus(HudProjector hud, EventLog log) {
        EventBus bus = new EventBus();
        bus.register(hud);
        bus.register(log);
        return bus;
    }

    /**
     * Creates the resolver that applies cell effects.
     *
     * @param clock time source for {@code finish(WON, now)} on an exit
     * @return the cell effect resolver
     */
    @Bean
    public CellEffectResolver cellEffectResolver(Clock clock) {
        return new CellEffectResolver(clock);
    }

    /**
     * Creates the spawner that places new gems.
     *
     * @param inhabitants creates the spawned gems (D6)
     * @return the gem spawner
     */
    @Bean
    public GemSpawner gemSpawner(InhabitantFactory inhabitants) {
        return new GemSpawner(inhabitants);
    }

    /**
     * Creates the single stateless engine shared by all games.
     *
     * @param bus       event bus
     * @param resolver  cell effects
     * @param spawner   gem spawner
     * @param clock     time source
     * @return the stateless engine shared by every game
     */
    @Bean
    public GameEngine gameEngine(EventBus bus, CellEffectResolver resolver, GemSpawner spawner, Clock clock) {
        return new GameEngine(bus, resolver, spawner, clock);
    }

    /**
     * Wires the facade, the only domain entry point used by the controllers.
     *
     * @param registry       game repository
     * @param catalogue      maze catalogue
     * @param inhabitants    inhabitant factory
     * @param strategies     strategy registry
     * @param engine         engine
     * @param hud            HUD observer
     * @param clock          time source
     * @param gemProbability p from {@code labyrinth.gems.probability}
     * @param maxGems        G from {@code labyrinth.gems.max}
     * @return the facade used by the controllers
     */
    @Bean
    public GameFacade gameFacade(GameRegistry registry, MazeCatalogue catalogue, InhabitantFactory inhabitants,
                                 StrategyRegistry strategies, GameEngine engine, HudProjector hud, Clock clock,
                                 @Value("${labyrinth.gems.probability:0.15}") double gemProbability,
                                 @Value("${labyrinth.gems.max:3}") int maxGems) {
        return new GameFacade(registry, catalogue, inhabitants, strategies, engine, hud, clock,
                gemProbability, maxGems);
    }

    /**
     * CORS for the Angular dev server. Declared as a bean (not by implementing WebMvcConfigurer
     * on this class) so {@code @WebMvcTest} does not pull this whole configuration in.
     *
     * @return MVC configurer allowing http://localhost:4200 on /api/**
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:4200")
                        .allowedMethods("GET", "POST", "DELETE", "OPTIONS")
                        .exposedHeaders("Location");
            }
        };
    }
}
