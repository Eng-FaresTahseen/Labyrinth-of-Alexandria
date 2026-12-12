# Maze file formats

## JSON (`server/src/main/resources/mazes/*.json`), read by `JsonMazeSource`

```json
{
  "id": "upper-gallery",
  "name": "Upper Gallery",
  "rows": ["############", "#S...#.....#", "..."],
  "loopholes": [ { "a": [5, 3], "b": [1, 7] } ]
}
```

| Char | Cell |
|---|---|
| `#` | WALL |
| `.` | FLOOR |
| `S` | ENTRANCE (exactly one) |
| `E` | EXIT (one or more) |
| `O` | WELL |
| `L` | LOOPHOLE |

- `x` is the column and `y` is the row, both starting at 0.
- Every `L` cell must appear in exactly one pair in `loopholes`.

## Legacy text (`*.txt`), read by `LegacyTextMazeAdapter`

- Lines that start with `;` are comments.
- The grid uses the same characters as the JSON format, with one difference: a loophole is a letter `A`–`Z`, and each letter appears exactly twice. The two cells with the same letter form a pair.

See `catacomb-legacy.txt` for an example.

## Shipped mazes

All three pass the validator rules (D10).

| id | Size | Notes |
|---|---|---|
| `upper-gallery` | 21×15 | 3 wells, 1 loophole pair, 1 exit |
| `burial-chambers` | 15×13 | 2 wells, 1 loophole pair, 2 exits |
| `catacomb-legacy` | 10×8 | legacy format, 1 well, 1 loophole pair |
