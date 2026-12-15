# Color Shift Puzzle

INFO5100 Final Project - Group 4

A Java Swing desktop puzzle. The board has M x N colored tiles, one color per row. The computer mixes the tiles, and the player shifts whole rows and columns (a tile that leaves one side comes back on the other side) until every row has its own color again, in the original order. Fewer moves give a better result.

## Run the game
Needs Java 11 or newer.

- Double-click `ColorShiftPuzzle.jar`, or run `java -jar ColorShiftPuzzle.jar` in a terminal in this folder.
- From the source code (needs a JDK): `javac *.java`, then `java PuzzleApp`.
- In an IDE (IntelliJ, Eclipse, VS Code): open this folder as the project and run `PuzzleApp`.

Start the game from this folder: the scores are saved in `scores.csv` next to the program, and it already holds our team's results.

## How to play
1. Enter your name (**Player**), the board size (**Rows** and **Cols**, 2 to 10) and the **Start** method:
   - **Shuffle**: the computer starts from the solved board and makes X random moves without showing them (**Hidden moves**, 1 to 500).
   - **Scramble**: all tiles are placed randomly. Every scramble can be solved.
2. Click **New Game**.
3. Click the arrow buttons around the board to shift a row (← →) or a column (↑ ↓). The **Target** panel shows which color belongs to which row.
4. The status line shows the moves and the time. The clock starts with the first move.
5. When every row has its own color, the puzzle is solved and the scoreboard opens.

- **Restart** goes back to the start of the same puzzle. A restarted puzzle is practice and is not saved.
- **Scoreboard** shows every saved game of one setting, best first: fewest moves, and less time when the moves are equal. Games are only compared with games of the same setting (start method, hidden moves and board size); choose another setting in the list to see its games.
- **Rest reminder after**: after 1 minute, 1 hour or 24 hours (default) of playing, a message reminds the player to take a break.

## Files
| File | Content |
|---|---|
| `ColorShiftPuzzle.jar` | The game, ready to run |
| `*.java` | Source code (classes below) |
| `scores.csv` | Saved games: a header line, then one game per line; can be opened in Excel |
| `package.bat` | Build script: compiles, runs the unit tests, builds the JAR |

| Class | Role |
|---|---|
| `PuzzleApp` | Program entry point |
| `PuzzleWindow` | View + Controller (Swing): settings, board, arrow buttons, status line, rest reminder |
| `ScoreboardDialog` | View: the scoreboard window |
| `Board` | Model: the grid, row and column shifts, solved check |
| `Game` | Model: one puzzle - moves, time, restart |
| `StartMethod` | Interface for the start method (Strategy pattern) |
| `ShuffleStart`, `ScrambleStart` | The two start methods |
| `GameSetting` | Start method + hidden moves + board size |
| `Scoreboard`, `ScoreEntry` | Save the games to `scores.csv` and read them back |
| `ClockThread`, `Tickable` | Thread that counts the time once per second |
| `PuzzleTest` | Unit tests (not part of the JAR) |

## Tests and build
- Unit tests: `javac *.java`, then `java PuzzleTest`.
- `package.bat` (double-click, needs a JDK): compiles the classes for Java 11, runs the unit tests and stops if one fails, then builds `ColorShiftPuzzle.jar` in this folder.
