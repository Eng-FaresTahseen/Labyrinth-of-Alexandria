package com.alexu.cse223.labyrinth.config;

/**
 * Composition root (@Configuration): Clock, GameRegistry.getInstance(), MazeCatalogue, EventBus + listeners, GameEngine, GameFacade.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 10</p>
 */
public class AppConfig {
    // TODO public API (see the diagram):
    //   @Bean Clock clock()  -> Clock.systemUTC()
    //   @Bean GameRegistry gameRegistry()  -> GameRegistry.getInstance()
    //   @Bean MazeCatalogue mazeCatalogue(), EventBus eventBus(), GameEngine gameEngine(), GameFacade gameFacade()
}
