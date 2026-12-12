# Design decisions

Section 2 of the spec says: *"Where it is silent, you may decide freely — but state your decision in the README."*
This file lists those decisions. The README links here.

## Rules of the game

**D1. An enemy and a gem on the hero's target cell.** `CellEffectResolver` checks in a fixed order. First, an enemy on the cell: the hero gets `LifeLost(ENEMY)` and is respawned at the ENTRANCE, and **the gem stays where it is**. Only when there is no enemy does it look at the cell type: EXIT, then WELL, then LOOPHOLE, then a gem on FLOOR. Enemies may stand on a gem without picking it up. *(Diagram 14.)*

**D2. Cells enemies may enter.** Enemies move only onto **FLOOR**. So besides WALL, WELL and LOOPHOLE (which the spec forbids), enemies also never enter **ENTRANCE** or **EXIT**. This adds two restrictions and removes none, so the spec rule still holds. The reasons:
- An enemy can never be waiting on the respawn point, so a respawn can never cost a second life in the same turn.
- Reaching an EXIT always means winning; there is no win-or-lose question.
- Side effect: the hero is safe while standing on the ENTRANCE. The Hard strategy then waits on a cell next to it.

`MovementContext.legalNeighbours()` also excludes cells occupied by another enemy, but **not** the hero's cell. If no neighbour is legal, the enemy stays where it is. *(Diagram 07.)*

**D3. `LifeLost` carries `respawnAt`.** A respawn does not publish `HeroMoved`, and the HUD only learns things from events. So `LifeLost(cause: LossCause, livesLeft, respawnAt)` is how the HUD finds out the new position. *(Diagram 09.)*

**D4. Loophole non-retriggering.** A LOOPHOLE takes effect only when the hero **walks** onto it as the result of a player move. Arriving at the partner by teleport does not run `CellEffectResolver` again. If the hero later walks off the partner and back onto it, that is a new walk, so it triggers. The partner is always a safe cell: enemies never stand on a LOOPHOLE, and gems spawn only on FLOOR. Test: `loophole_arrivalDoesNotRetrigger`. *(Diagram 14.)*

**D5. Lives.** `Hero.START_LIVES = 3` and `Hero.MAX_LIVES = 5`. `gainLife()` sets `lives = min(lives + 1, MAX_LIVES)`.

**D6. Free FLOOR cell (gem spawning).** A FLOOR cell with no hero, no enemy and no gem. If there is no such cell, no gem spawns. The defaults are `p = 0.15` and `G = 3`, set in `application.properties` and passed to the builder through `SessionConfig`.

**D7. Enemy placement and count.** `DefaultInhabitantFactory` places `LevelDescriptor.enemyCount` enemies (at least 2) on distinct, random, free FLOOR cells, using the session's `RandomSource`.

**D8. Turn order when the game ends.** If the hero wins or reaches 0 lives during step 2 (the hero's own move), the turn stops: enemies do not move and no gem spawns.

## Maze

**D9. WELL and LOOPHOLE are `CellType` values, and there is no EMPTY.** The spec says each cell is *exactly one* of the six types, so `CellType` has exactly six values. Gems and enemies are not cell types. They are inhabitants stored in `GameSession` and sit on top of a FLOOR cell, which is why a gem can disappear without the maze changing. An "empty" cell is simply a FLOOR with no inhabitant, so an EMPTY value would duplicate FLOOR.

**D10. Maze validation** (`MazeValidator`, run on every template at start-up): `8 ≤ W, H ≤ 40`, exactly one ENTRANCE, at least one EXIT, every LOOPHOLE paired with exactly one partner, and every EXIT reachable from the ENTRANCE by BFS through non-WALL cells. Any failure throws `InvalidMazeException`.

**D11. Mazes shipped.** At least two JSON mazes plus `catacomb-legacy.txt`, which is loaded through `LegacyTextMazeAdapter`.

**D12. The legacy text format** (this is the format the Adapter adapts):
```text
; id: catacomb-legacy
; legend: # WALL  . FLOOR  S ENTRANCE  E EXIT  O WELL  A-Z loophole pair (each letter exactly twice)
##########
#S..#....#
#.#.#.##.#
#.#...#A.#
#.###.#..#
#A..O....#
#.##.###E#
##########
```
Lines starting with `;` are comments; `#` already means WALL, so it cannot mark a comment. `LegacyTextMazeReader` (the adaptee) returns a raw `char[][]`, and `LegacyTextMazeAdapter` translates each character into a `MazeBuilder` call. This maze is 10×8, and its EXIT is reachable from the ENTRANCE (checked).

## HUD

**D13. No fog-of-war.** The whole maze is visible. This keeps the client simple, and the spec allows either choice.

**D14. Compass.** The arrow gives the straight-line bearing from the hero to the **nearest exit** (by Euclidean distance; ties go to the first exit in maze order). It is computed by `HudProjector` from the exits in `GameStarted` and the hero position carried in later events. `bearingDegrees` uses 0° = up (north) and grows clockwise, with the screen y axis pointing down; `compass8` is the nearest of N, NE, E, SE, S, SW, W, NW. The client may show either one. A path-aware arrow is not implemented.

**D15. HUD state lifecycle.** `HudProjector` keeps its state in a `ConcurrentHashMap<gameId, HudState>`, because requests for different games run on different threads. `GameStarted` creates the state, or overwrites it on a restart. `GameDeleted` (published by `GameEngine.discard`, which `GameFacade.deleteGame` calls) removes it. `EventLog` cleans up the same way, so the facade never needs to know which observers keep state.

## Architecture

**D16. The strategy is chosen once, at creation.** `GameSessionBuilder.build()` calls `StrategyRegistry.forLevel(levelId)` once and stores the result in `GameSession`. The engine reads `session.strategy()` on every turn. There were two reasons:
- `GameEngine` is a single bean that serves every game, so a strategy field on the engine would let one game overwrite another game's strategy.
- An unknown `levelId` now fails inside `build()`, before `save()`, so no orphan session is ever stored.

This matches the spec wording "selected by level at game creation".

**D17. The strategy interface lives in `domain.model`.** `GameSession` holds an `EnemyMovementStrategy`, and the strategy implementations need `Maze` and `Position`. If the interface stayed in `domain.strategy`, the two packages would depend on each other (a cycle). So the interface, `MovementContext` and `LevelDescriptor` move to `model`, and the implementations plus `StrategyRegistry` stay in `strategy`. Adding a 4th level is still one new class in `strategy`.

**D18. `MazeSource` and `MazeCatalogue` live in `domain.creation`.** The format adapters depend on `MazeBuilder`, and the builder depends on the catalogue. Keeping the interface and the catalogue in `creation` makes the dependency run one way only (adapter → creation), so there is no cycle. *(Diagram 11 is acyclic.)*

**D19. `GameSessionBuilder` is not a Spring bean.** It holds per-request state (`mazeId`, `seed`, …), so `GameFacade` creates a new one for each `startGame` or `restart`. A shared singleton builder would mix up two concurrent requests.

**D20. Injected `java.time.Clock`.** `startedAt = clock.instant()` at build time and `endedAt = clock.instant()` at `finish`. Score's `elapsed = endedAt − startedAt`. Production code uses `Clock.systemUTC()` (a bean in `AppConfig`), and tests use `Clock.fixed(...)`. Time never affects the rules, but this is what makes `Score` testable, the same idea as `RandomSource`.

**D21. Seed.** If the request has no seed, the builder uses `clock.millis()` and **stores the seed in `SessionConfig`**. A restart therefore always replays the same game. The game id is a random UUID; it identifies the game and plays no part in the game rules.

**D22. Restart.** `POST /restart` is allowed in any status. It keeps the **same `gameId`**, player name and `SessionConfig` (including the seed). `GameSessionBuilder.restartOf(old)` builds a new session, `save()` overwrites the old one, and `begin()` publishes `GameStarted`, which resets the HUD.

**D23. Spring in the domain.** Classes in `domain.strategy` may carry `@Component` (`org.springframework.stereotype`). The domain never imports `org.springframework.web.*`. Tests build the registry by hand, without a Spring context:
```java
new StrategyRegistry(List.of(new RandomWalkStrategy(), new GreedyChaseStrategy(3),
                             new ShortestPathChaseStrategy(new AStarPathFinder())));
```

**D24. Package layout.** `adapter` and `repository` sit inside `domain`, whereas the spec suggests putting them at the top level ("adapt, but justify"). Both hold only domain code, and with everything under `domain` the "no Spring Web in the domain" rule needs only one package checked.

**D25. API naming.** The request field the spec calls `level` is named `levelId` everywhere (request, DTOs, domain), so the code uses one consistent name. `DELETE` returns `204`. A finished game's `GameStateDto` includes `score`, so the game-over screen still works after a page reload.

**D26. A hunter whose target is out of reach.** When the hero stands on the ENTRANCE or a LOOPHOLE (cells no enemy may enter), or in a part of the maze an enemy cannot reach, the Hard hunter does not freeze and does not besiege the safe cell: it patrols (see D28).

**D27. Enemies go home after every lost life.** Whenever the hero loses a life, every enemy returns to its starting cell, together with the hero's respawn at the ENTRANCE. Each life therefore starts from the same position as the first one.

**D28. Every Hard game is winnable.** Four perfect chasers that move as fast as the hero cannot be beaten in many placements (on Upper Gallery about 19 of 20 random placements were unwinnable). So the Hard strategy is deterministic: it uses no random numbers, and when there is nobody to chase an enemy patrols by a fixed rule that depends only on its own cell. An enemy also only hunts a hero within its detection range (8 cells, Manhattan distance); farther away it patrols too, so no path is computed (`EnemyMovementStrategy.isDeterministic()`). With no randomness, `SolvabilityChecker` can search the whole game (hero cell + enemy cells) with an A* search (guided by the distance to the nearest EXIT with the enemies ignored, and limited to a fixed number of states when a placement is drawn) that replays the `GameEngine` turn rules and the strategy itself, and look for a route to an EXIT that never loses a life. `GameSessionBuilder` draws the enemy placement again (from the game's seeded random source, so the same seed still gives the same game) until such a route exists (several candidates are checked in parallel, and the earliest one in draw order wins, so a seed still gives the same game). If four enemies do not work it tries three, then two. If no placement works at all, the first draw is kept. Easy and Medium use random numbers and are not checked. Gems are ignored by the check, since they only add lives. Test: `HardLevelSolvabilityTest`.
