# Tic Tac Toe (Java)

A Tic Tac Toe game with a graphical interface, written in Java with Swing.

## Features

- Two-player mode and a mode against the computer
- Three difficulty levels: Easy, Medium and Hard (Hard uses the Minimax algorithm and cannot be beaten)
- Choice of who makes the first move against the computer
- Scoreboard for wins, draws and games played
- The winning line is highlighted
- Save a game to a file and load it again

## Requirements

A Java Development Kit (JDK), version 17 or newer. Check with:

```bash
java -version
```

## How to run

1. Download the files, or clone the repository:

   ```bash
   git clone https://github.com/samiatasnim128/TicTacToe-Java.git
   cd TicTacToe-Java
   ```

2. Compile:

   ```bash
   javac *.java
   ```

3. Start the game:

   ```bash
   java TicTacToe
   ```

You can also open the folder in an IDE (for example VS Code, IntelliJ IDEA or Eclipse) and run `TicTacToe.java`.

## How to play

Click an empty cell to place your symbol. X always makes the first move. The buttons below the board:

| Button | What it does |
| --- | --- |
| New game | Clears the board and starts a new round |
| Switch mode | Changes between two players and playing against the computer |
| Save game / Load game | Saves the current game to a file or loads a saved one |
| Level | Changes the difficulty: Easy, Medium, Hard |
| First move | Chooses whether you or the computer starts |

## Files

| File | Content |
| --- | --- |
| `TicTacToe.java` | Game logic and the `main` method |
| `Board.java` | The window, the cells and the buttons |
| `ComputerPlayer.java` | The computer player and its strategies |
| `TicTacToeFileIO.java` | Saving and loading games |
