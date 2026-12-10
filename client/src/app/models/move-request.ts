import { Direction } from "./direction";

/** Body of POST /games/{id}/moves */
export interface MoveRequest {
    direction : Direction;
}