# Minesweeper Game

A complete JavaFX implementation of the classic Minesweeper game with all standard features and more.

## Features

### Core Gameplay
- **Standard Minesweeper Rules**: Click to reveal cells, right-click to flag mines
- **First-Click Safety**: First click is always safe - mines are placed after the first click
- **Flood Fill**: Automatically reveals adjacent cells when clicking on empty cells
- **Mine Counter**: Shows remaining mines (total mines - flagged cells)
- **Game Timer**: Tracks elapsed time during gameplay

### Difficulty Levels
- **Easy**: 9x9 grid with 10 mines
- **Medium**: 16x16 grid with 40 mines
- **Hard**: 16x30 grid with 99 mines
- **Custom**: Configure your own grid size and mine count

### Leaderboard System
- **Top 10 Scores**: Tracks the top 10 fastest times for each difficulty level
- **Persistent Storage**: Leaderboard data is saved to disk (~/.minesweeper/minesweeper_leaderboard.json)
- **Per-Difficulty Rankings**: Separate leaderboards for Easy, Medium, and Hard difficulties
- **Player Names**: Enter your name when you achieve a top score
- **Date Tracking**: View when each score was achieved

### User Interface
- **Classic Look**: Windows 95-style minesweeper appearance with 3D borders
- **Emoji Indicators**: Smiley face shows game state (playing, won, lost)
- **Color-Coded Numbers**: Numbers 1-8 displayed in different colors for easy recognition
- **Menu System**: Easy access to new games, difficulty selection, and leaderboard
- **Responsive Design**: Window automatically resizes based on board size

## Requirements

- Java 17 or higher
- Maven 3.6 or higher

## Building and Running

### Option 1: Using Maven (Recommended)

```bash
# Compile the project
mvn clean compile

# Run the game
mvn javafx:run
```

### Option 2: Package as JAR

```bash
# Create executable JAR
mvn clean package

# Run the JAR (requires JavaFX runtime)
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -jar target/minesweeper-1.0.0.jar
```

## How to Play

### Basic Controls
- **Left Click**: Reveal a cell
- **Right Click**: Toggle flag on/off
- **Reset Button**: Start a new game with the same difficulty

### Objective
Reveal all cells that don't contain mines without clicking on any mine.

### Game Rules
1. Numbers indicate how many mines are adjacent to that cell (including diagonals)
2. Flag cells you suspect contain mines
3. The mine counter shows: Total Mines - Flagged Cells
4. The timer starts on your first click
5. Game ends when you hit a mine (loss) or reveal all safe cells (win)

### Menu Options
- **Game > New Game**: Restart with current difficulty
- **Game > Leaderboard**: View top scores
- **Game > Exit**: Close the game
- **Difficulty**: Select from Easy, Medium, Hard, or Custom

### Custom Game
1. Select **Difficulty > Custom**
2. Configure:
   - Rows (5-30)
   - Columns (5-50)
   - Mines (1-200)
3. Click OK to start

Note: Custom games do not save to the leaderboard.

## Project Structure

```
minesweeper/
├── src/main/java/org/vajradevam/minesweeper/
│   ├── MinesweeperApp.java           # Main application entry point
│   ├── model/
│   │   ├── Board.java                # Game board logic
│   │   ├── Cell.java                 # Individual cell model
│   │   ├── Difficulty.java           # Difficulty level enum
│   │   └── LeaderboardEntry.java     # Leaderboard entry model
│   ├── controller/
│   │   └── GameController.java       # Game state and timer management
│   ├── view/
│   │   ├── GameView.java             # Main game window
│   │   ├── CellButton.java           # Custom cell button component
│   │   └── LeaderboardView.java      # Leaderboard dialog
│   └── util/
│       ├── LeaderboardManager.java   # Leaderboard persistence
│       └── LocalDateTimeAdapter.java # JSON date serialization
└── src/main/resources/org/vajradevam/minesweeper/
    └── styles.css                    # CSS styling
```

## Technical Details

### Technologies Used
- **JavaFX 21**: UI framework
- **Maven**: Build and dependency management
- **Gson**: JSON serialization for leaderboard data

### Key Algorithms
- **Mine Placement**: Random placement with first-click exclusion
- **Neighbor Calculation**: 8-directional adjacency check
- **Flood Fill**: Recursive cell revelation for empty cells
- **Win Detection**: Checks if all non-mine cells are revealed

### Data Persistence
Leaderboard data is stored in JSON format at:
- **Unix/Linux/Mac**: `~/.minesweeper/minesweeper_leaderboard.json`
- **Windows**: `C:\Users\<username>\.minesweeper\minesweeper_leaderboard.json`

## License

This project is open source and available under the MIT License.

## Credits

Developed using JavaFX and Maven.
Classic Minesweeper game concept by Microsoft.
