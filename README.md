# The Labyrinth of Alexandria

CSE 223: Programming II. A maze-escape game built with Spring Boot (REST) and Angular.

## Build and run

Requirements: JDK 17 or newer, Node.js 20.19+ (or 22.12+). Maven is not needed: the project ships
the Maven wrapper. Run the backend and client in separate terminals from the repository root:

1. `cd server && ./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`) — starts the API at `http://localhost:8080`.
2. `cd client && npm install && npm start` — starts the client at `http://localhost:4200`.
3. `cd server && ./mvnw test` (Windows: `mvnw test`) — runs the backend tests; the JaCoCo report is written to `server/target/site/jacoco/index.html`.

Javadoc: `cd server && ./mvnw javadoc:javadoc` (Windows: `mvnw javadoc:javadoc`) (output in `server/target/reports/apidocs`).

## Design
- UML diagrams and design documents: [`docs/uml`](docs/uml/README.md)
- Assumptions and design decisions: [`docs/uml/design-decisions.md`](docs/uml/design-decisions.md)
- Design patterns: [`docs/uml/pattern-table.md`](docs/uml/pattern-table.md)

## API

The base URL is `http://localhost:8080/api`.

| Method and route | Request | Success response | Errors |
|---|---|---|---|
| `GET /mazes` | None | `200 MazeSummary[]` (`id`, `name`, `width`, `height`) | — |
| `GET /levels` | None | `200 Level[]` (`id`, `displayName`, `enemyCount`) | — |
| `POST /games` | `StartGameRequest`: `{ playerName, mazeId, levelId, seed? }` | `201 GameState` and `Location` header | `400` invalid or missing fields/level; `404` unknown maze |
| `GET /games/{id}` | None | `200 GameState` | `404` game not found |
| `POST /games/{id}/moves` | `{ "direction": "UP" \| "DOWN" \| "LEFT" \| "RIGHT" }` | `200 TurnResult`: `{ state, events, hud }` | `400` wall or invalid body; `404` game not found; `409` game over |
| `GET /games/{id}/hud` | None | `200 Hud`: `{ lives, x, y, turn, bearingDegrees, compass8, gemsCollected, levelId }` | `404` game not found |
| `POST /games/{id}/restart` | None | `200 GameState` (same game id) | `404` game not found |
| `DELETE /games/{id}` | None | `204` no body | `404` game not found |

`GameState` has the shape `{ gameId, status, playerName, levelId, turn, width, height, grid, hero,
lives, enemies, gems, gemsCollected, score }`; `status` is `IN_PROGRESS`, `WON`, or `LOST`, and
`score` is `null` while the game is in progress. Otherwise, `score` contains `gemsCollected`,
`turnsTaken`, `livesRemaining`, and `elapsedSeconds`. A `TurnResult` has the shape
`{ state: GameState, events: GameEvent[], hud: Hud }`; each event has a `type` and a `payload`
containing its `gameId`, turn, and event-specific data. The event names include `HeroMoved`,
`LifeLost`, `GemCollected`, `GemSpawned`, `TeleportedThroughLoophole`, `TurnCompleted`, and
`GameEnded`.

## Assumptions
- Coordinates use `x` for columns and `y` for rows; `y` increases downwards. The grid is indexed as
  `grid[y][x]` and uses `# . S E O L` for wall, floor, entrance, exit, well, and loophole.
- The server is authoritative for movement, collisions, lives, gem collection, and game completion.
  The client submits directions and displays the returned state, events, and HUD.
- A move response contains the events and HUD for that turn. `GET /games/{id}/hud` is for restoring
  the HUD after a page reload, not for polling.
- Games are held in memory; a game id from before a server restart may return `404`.
- The API allows cross-origin requests from `http://localhost:4200`.
- The whole maze is visible (no fog-of-war). The compass points along the straight line to the nearest exit.
- Enemies only stand on FLOOR cells, so the ENTRANCE and the loophole cells are safe. While the hero stands
  on one, Medium and Hard enemies wander instead of waiting next to her (D26).
- After every lost life (enemy or well) all enemies go back to their spawn cells (D27), and enemies spawn
  at least 6 steps from the entrance (D28). See `docs/uml/design-decisions.md`.

## Video
_[link](https://drive.google.com/file/d/1eGc5FaUiGGrzcXeJXlqsVB8WZaXjHl-r/view?usp=sharing)._
