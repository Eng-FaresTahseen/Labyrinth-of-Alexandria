# Use-case scenario: Play Turn

Textual description of the main scenario of the use-case diagram (01), required by section 6.1 of the spec.
Diagrams: 03 and 04 (sequence) and 12 (activity).

| | |
|---|---|
| **Use case** | Play Turn |
| **Primary actor** | Player |
| **Includes** | Move Hero, Apply Cell Effects, Move Enemies, Spawn Gem, Notify Observers |
| **Extended by** | Win Game, Lose Game (on Play Turn) · Reject Illegal Move (on Move Hero) · Lose Life, Teleport, Collect Gem (on Apply Cell Effects) |
| **Preconditions** | A game with this `gameId` exists in the `GameRegistry` and its status is `IN_PROGRESS`. |
| **Postconditions (success)** | `turn` increased by 1. Every event of the turn has been published, and the response carries the new `GameStateDto` plus the events. |

## Main flow

1. The Player presses an arrow key, and the client sends `POST /api/games/{id}/moves {"direction": ...}`.
2. `GameController` passes the request to `GameFacade.move(id, direction)`, which finds the session and calls `GameEngine.playTurn`.
3. **Hero moves:** the engine checks the target cell, moves the hero one cell, increments `turn` and publishes `HeroMoved`.
4. **Cell effect** (`CellEffectResolver`). An enemy on the cell is checked first: if there is one, the hero gets `LifeLost(ENEMY)` and goes back to the ENTRANCE. Otherwise the cell type decides: EXIT means the game is won, WELL costs a life and sends the hero to the ENTRANCE, LOOPHOLE teleports the hero to its partner, and a gem on FLOOR gives +1 life (5 at most).
5. **Enemies move:** each enemy takes one step, chosen by the strategy that the session has held since creation.
6. **Collision re-check:** if an enemy now shares the hero's cell, the hero loses a life and goes back to the ENTRANCE.
7. **World:** with probability *p*, and only while fewer than *G* gems are on the board, a gem appears on a free FLOOR cell (`GemSpawned`).
8. **Observers / HUD:** `TurnCompleted` is published. `HudProjector`, which has seen every event of the turn, updates the HUD state.
9. The API returns `200 OK` with a `TurnResultDto`. The board and the HUD are redrawn.

## Alternative flows

| Id | Condition | Where | Outcome |
|---|---|---|---|
| A1 | The target cell is a WALL or outside the grid | step 3 | `IllegalMoveException` → **400** `ErrorDto`. The turn is not consumed and no event is published. |
| A2 | The game is already WON or LOST | step 3 (first check) | `GameFinishedException` → **409** `ErrorDto`. |
| A3 | No game has this `gameId` | step 2 | `GameNotFoundException` → **404** `ErrorDto`. |
| A4 | The hero steps onto an EXIT | step 4 | `GameEnded(WON, score)`. The turn stops here, so enemies do not move. |
| A5 | Lives reach 0 | step 4 or 6 | `GameEnded(LOST, score)`. The turn stops. |
| A6 | The hero enters a LOOPHOLE | step 4 | `TeleportedThroughLoophole`. Arriving at the partner does **not** apply that cell's effect again. |
| A7 | The direction is missing or invalid in the request body | step 1 | **400** `ErrorDto`, from validation in the api layer. |
