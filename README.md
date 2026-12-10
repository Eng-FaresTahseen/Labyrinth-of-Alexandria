# The Labyrinth of Alexandria

CSE 223: Programming II. A maze-escape game built with Spring Boot (REST) and Angular.

## Build and run

Run the backend and client in separate terminals from the repository root:

1. `cd server && mvn spring-boot:run` — starts the API at `http://localhost:8080`.
2. `cd client && npm install && npm start` — starts the client at `http://localhost:4200`.
3. `cd server && mvn test` — runs the backend test suite.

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

## Video
_TODO: link._
