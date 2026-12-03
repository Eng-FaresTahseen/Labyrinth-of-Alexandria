# Traceability: spec requirements → design

Legend: ✅ covered by the design · ⏳ design ready, proven only in code/tests · ❌ missing.
Diagram numbers refer to `docs/uml/NN_*.puml`.

## Section 2: Functional requirements

| Req. | Requirement | Covered by | Status |
|---|---|---|---|
| 2.1 | W×H grid, 8 ≤ W, H ≤ 40, six cell types | `Maze`, `CellType` (05); `MazeValidator` size check (07) | ✅ |
| 2.1 | Exactly one ENTRANCE, at least one EXIT, EXIT reachable; loader rejects otherwise | `MazeValidator` + `BfsPathFinder` → `InvalidMazeException` (07, D10) | ✅ |
| 2.1 | Loopholes in pairs, no life lost, no immediate re-trigger | `Maze.loopholePairs`, `loopholePartner()` (05); activity 12; D4 | ✅ |
| 2.1 | At least two mazes, loadable by id | `MazeCatalogue.load(mazeId)`, `GET /api/mazes` (07, 09); D11 | ⏳ the maze files themselves |
| 2.2 | Turn order: hero → cell effect → enemies → re-check → gem → HUD | Activity 12; sequences 03, 04; scenario | ✅ |
| 2.2 | Start on ENTRANCE with 3 lives; 4 directions | `Hero.START_LIVES`, `Direction` (05); sequence 02 | ✅ |
| 2.2 | WALL / off-grid move rejected, turn not consumed | Activity 12 step 1; `IllegalMoveException` → 400 | ✅ |
| 2.2 | Enemy contact in both directions → −1 life, back to ENTRANCE | Activity 12 steps 2 and 4; `LifeLost(ENEMY, livesLeft, respawnAt)` (08); 03 | ✅ |
| 2.2 | Well → −1 life, back to ENTRANCE | Activity 12; `LifeLost(WELL, …)` | ✅ |
| 2.2 | Gem → +1 life (max 5); random spawn with p, G | `Hero.gainLife()`, `MAX_LIVES`; `GemSpawner`, `SessionConfig.gemProbability/maxGems` (04, 10); D6 | ✅ |
| 2.2 | 0 lives → LOST; EXIT → WON; finished game accepts no moves | `GameStatus`, `finish()`; activity 12; `GameFinishedException` → 409 | ✅ |
| 2.2 | Score: gems, turns, lives, elapsed time | `Score` (05), `GameEnded.score` (08), `GameStateDto.score` (09), `Clock` (D20) | ✅ |
| 2.3 | Level chosen at start; Easy / Medium / Hard behaviour | Three strategies (06); `levelId` in `POST /api/games` (02) | ✅ |
| 2.3 | Enemies never in WALL / WELL / LOOPHOLE; never two on one cell | `MovementContext.legalNeighbours()` (06); D2 | ✅ |
| 2.3 | 4th level = new class + registration only | `StrategyRegistry(List<…>)` + `@Component` (06 legend) | ✅ (must be demonstrated live in the Q&A) |
| 2.4 | HUD shows lives, (x, y), turn, compass, gems, level | `HudSnapshot` / `HudDto` (08, 09); `HudComponent` (11) | ✅ |
| 2.4 | HUD fed by events; engine knows no HUD | `EventBus` → `HudProjector` (08); 03, 04 | ✅ |
| 2.5 | No `Math.random()`; seeded replay | `RandomSource`, `SeededRandomSource` (05); seed stored in `SessionConfig` (D21) | ✅ |

## Section 3: Architecture

| Req. | Requirement | Covered by | Status |
|---|---|---|---|
| 3 | Java 17+, Spring Boot, Spring Web, Maven/Gradle | Code phase | ⏳ |
| 3 | Three layers with DI: api → facade → domain | Package diagram 11 (acyclic); `AppConfig` (10) | ✅ |
| 3 | Domain imports nothing from `org.springframework.web`; playable with no server | 08/09/10 legends; D23; strategy tests without Spring | ✅ (enforce with an ArchUnit test or a grep in CI) |
| 3 | Angular MVC: components, services, typed models; no rules in TypeScript | Diagram 11 (client) | ✅ at package level; no client class diagram |
| 3 | Persistence optional, behind a repository interface | `GameRepository` ← `GameRegistry` (10) | ✅ |
| 3.1 | 7 resource-oriented endpoints, documented | `GameController`, `CatalogueController`, routes legend (09) | ✅ (API docs still to be written in the README) |
| 3.1 | 400 / 404 / 409 with a structured error body | `ApiExceptionHandler`, `ErrorDto` (09); scenario A1–A3, A7 | ✅ |

## Section 4: Design patterns

| Pattern | Covered by | Status |
|---|---|---|
| 2 creational (Factory + Builder; Prototype as a bonus) | `InhabitantFactory`, `GameSessionBuilder`, `MazeBuilder`, `Maze.copy()` (07) | ✅ |
| Singleton + relation to Spring scope | `GameRegistry` + `Holder` + `AppConfig` (10); pattern-table.md | ✅ |
| Facade | `GameFacade` (10) | ✅ |
| Observer (HudProjector, event log; achievement tracker optional) | `EventBus`, `HudProjector`, `EventLog` (08). The achievement tracker was deliberately dropped | ✅ |
| Strategy, selected at game creation | 06; D16 | ✅ |
| Adapter, honest | `LegacyTextMazeAdapter` + a real legacy maze file (07, D12) | ✅ |
| Pattern table with class names | pattern-table.md | ✅ |

## Section 6: Documentation and UML

| Req. | Requirement | Covered by | Status |
|---|---|---|---|
| 6.1 | Use-case diagram: actors, use cases, include/extend | 01 | ✅ |
| 6.1 | Textual main scenario "play one turn" + alternative flows | scenario-play-turn.md | ✅ |
| 6.2 | Sequence: start a game | 02 | ✅ |
| 6.2 | Sequence: move with gem / life loss + HUD update | 04 (gem), 03 (life loss + HUD) | ✅ |
| 6.2 | Crosses layers: Angular service → Controller → Facade → Engine → Strategy / Observer → DTO → back | 03 and 04 contain every hop | ✅ |
| 6.3 | Javadoc of every public method | Code phase | ⏳ |
| 6.4 | Optional diagrams | Domain class (05), package (11), activity (12). State machine and deployment were dropped from the submission | ✅ |
| 6.5 | Report ≤ 12 pages, contribution statement | Not started | ❌ (not part of this milestone) |
| 7.2 | `/docs/uml`: diagrams as PDF/PNG **plus editable source** | `.puml` files are ready; **the PNG/PDF renders still have to be exported** | ⏳ |

## Gaps, stated honestly

1. **Section 5 (tests)** is outside this milestone, but the design already names the tests it requires, e.g. `loophole_arrivalDoesNotRetrigger` and strategy tests on a fixed seeded maze.
2. **API documentation in the README** has not been written yet; the routes exist only in the legend of diagram 10.
3. **A bad request body** (missing or invalid `direction`) must become a 400 `ErrorDto`. `ApiExceptionHandler` has to handle `HttpMessageNotReadableException` and `MethodArgumentNotValidException` as well, not only the domain exceptions.
4. The **Angular side** has no class diagram, only the package view in 12. The spec does not require one.
5. **The 4th-level claim** and **80 % coverage** can only be proven in code.
