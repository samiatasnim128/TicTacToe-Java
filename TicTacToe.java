import java.awt.EventQueue;
import java.io.IOException;
import javax.swing.Timer;

/**
 * Represents a Tic Tac Toe Game
 * X starts
 * O responds
 *
 * Project work
 * Programming 1
 * winter semester 2026/27
 *
 */
public class TicTacToe {

	// constants and attributes
    public static final int PLAYER_X = 1;
    public static final int PLAYER_O = -1;
    public static final int EMPTY = 0;
    public static final int DRAW = 2;
    public static final int UNDECIDED = 3;

    /** ----- MAIN TASK 2b (Check game over) -----
     * The board is static, because the framework declares isGameFinished() as static
     * and a static method can only use static variables.
     * static  = belongs to the class itself, not to one object.
     * final   = the variable always refers to the same array (the cells inside can still change).
     * private = only usable inside this class.
     **/
    private static final int[] board = new int[9];

    /** ----- MAIN TASK 2b (Check game over) -----
     * The 8 winning lines, each given as three cell numbers:
     *     0 | 1 | 2
     *     3 | 4 | 5
     *     6 | 7 | 8
     * Public, because ComputerPlayer (MAIN TASK 3) uses the same list.
     * int[][] is an array of arrays: WIN_LINES[0] is {0, 1, 2} and WIN_LINES[0][1] is 1.
     **/
    public static final int[][] WIN_LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},   // rows
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},   // columns
        {0, 4, 8}, {2, 4, 6}               // diagonals
    };
    private boolean gameOver;
    private int currentPlayer = PLAYER_X;
    private int movesPlayed;
    private boolean computerEnabled;

    /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
     * Level of the computer: ComputerPlayer.EASY, MEDIUM or HARD. The game starts on Easy.
     **/
    private int level = ComputerPlayer.EASY;

    /** ----- BONUS TASK 3 (Scoreboard) -----
     * Three counters. Not reset by newGame(), so the score is kept from game to game.
     * An int field starts at 0 automatically.
     **/
    private int xWins;
    private int oWins;
    private int draws;

    /** ----- BONUS TASK 4 (Who starts against the computer) -----
     * X always starts (the save files rely on it), so the starting side plays X.
     * A boolean field starts as false automatically.
     **/
    private boolean computerStarts;   // false = human starts, true = computer starts

    /** ----- BONUS TASK 5 (Short pause before the computer moves) -----
     * Without a pause the computer answers in the same instant as the click, and its move cannot be seen separately.
     **/
    private static int computerDelayMs = 500;   // pause in milliseconds, 0 = no pause
    private boolean computerThinking;           // true while the pause is running
    private Timer computerTimer;                // plays the computer's move after the pause
    private final Board view;
    private final ComputerPlayer computer = new ComputerPlayer();

    /**
     * Realize a move
     */
    /** ----- MAIN TASK 2a (Make a move) -----
     * Called on every cell click. Returns true if the move was made, false if not.
     * Process: validate the move, store it in the board array, show it in the window, count it, then switch to the opponent.
     * The return type boolean means the method answers with true or false.
     **/
    public boolean makeMove(int position) {
        // Validate the move: game running, cell exists, cell empty
        // Logical operator Or to check if any of the conditions is true.
        // "return false" ends the method immediately, the code below is skipped.
        if (gameOver || position < 0 || position >= board.length || board[position] != EMPTY) {
            return false;
        }

        /** ----- BONUS TASK 5 (Short pause before the computer moves) -----
         * During the pause it is still the computer's turn, so a click would place the computer's symbol.
         **/
        // Refuse clicks while the computer is thinking
        if (computerThinking) {   // a boolean can be used directly as a condition
            return false;
        }

        /** ----- MAIN TASK 2a (Make a move), continued ----- **/
        // Execute the move and update the board
        board[position] = currentPlayer;          // game data
        view.setCell(position, currentPlayer);    // window (MAIN TASK 1)

        // Count the move
        movesPlayed++;   // "++" adds 1

        /** ----- MAIN TASK 2b (Check game over) -----
         * isGameFinished() is called after the symbol is placed. gameOver is set when the game has ended.
         **/
        // Check whether the move ended the game
        // The result is stored in a variable, because it is used several times below.
        int result = isGameFinished();
        if (result != UNDECIDED) {   // "!=" means "not equal"
            gameOver = true;

            /** ----- BONUS TASK 3 (Scoreboard) -----
             * The only place where the score is counted, so a finished game loaded from a file is not counted a second time.
             **/
            // Add 1 to the counter of the result
            // if / else if / else: exactly one of the three branches runs.
            if (result == PLAYER_X) {
                xWins++;
            } else if (result == PLAYER_O) {
                oWins++;
            } else {
                draws++;
            }

            // Show the new score
            view.showScore(xWins, oWins, draws);

            /** ----- BONUS TASK 1 (Highlight the winning line) ----- **/
            // Colour the winning line
            showWinningLine();
        } else {
            /** ----- MAIN TASK 2a (Make a move), continued ----- **/
            // Switch to the opponent
            currentPlayer = getOpponent(currentPlayer);   // getOpponent returns -player: 1 becomes -1, -1 becomes 1
        }

        // Refresh the status text
        updateTitle();

        /** ----- MAIN TASK 3 (Add a computer player) -----
         * The computer answers after every successful move.
         **/
        // Let the computer move
        letComputerMove();

        return true;
    }

    /** ----- MAIN TASK 3 (Add a computer player) -----
     * Lets the computer move if computer mode is on, the game is running and it is the computer's turn.
     * Otherwise does nothing. A separate method, because it is needed in three places:
     * after a move, after loading a game and at the start of a new game.
     * private void: only callable inside this class, returns nothing.
     **/
    private void letComputerMove() {
        /** ----- BONUS TASK 4 (Who starts against the computer) -----
         * The starting side plays X.
         **/
        // Determine the computer's symbol
        // "condition ? a : b" is a short if/else: a if the condition is true, otherwise b. (Used Ternary Operator)
        int computerSymbol = computerStarts ? PLAYER_X : PLAYER_O;

        /** ----- MAIN TASK 3 (Add a computer player), continued ----- **/
        // Check whether it is the computer's turn
        // "&&" means AND: all three conditions must be true. "!" means NOT.
        if (computerEnabled && !gameOver && currentPlayer == computerSymbol) {

            /** ----- BONUS TASK 5 (Short pause before the computer moves) -----
             * A Timer is used instead of a sleep, because a sleep would freeze the window.
             **/
            // Move immediately if the pause is switched off
            if (computerDelayMs <= 0) {
                playComputerMove();
                return;   // "return" without a value leaves a void method early
            }

            // Block clicks and show "Computer is thinking..."
            computerThinking = true;
            updateTitle();

            // Start the timer that plays the move after the delay
            // "e -> { ... }" is a lambda: code that is handed over now and executed later by the timer.
            computerTimer = new Timer(computerDelayMs, e -> {   // runs later, when the delay is over
                computerThinking = false;
                playComputerMove();
            });
            computerTimer.setRepeats(false);                    // only one move
            computerTimer.start();
        }
    }

    /** ----- MAIN TASK 3 (Add a computer player) -----
     * Plays the computer's move with makeMove, exactly like a human move.
     * makeMove calls letComputerMove again, but this ends there: after the computer's move it is the human's turn.
     **/
    private void playComputerMove() {
        // Ask the computer player for a cell
        int computerMove = computer.bestMove(this);   // "this" is the current game object

        // Play the cell
        if (computerMove != -1) {   // -1 = no move possible
            makeMove(computerMove);
        }
    }

    /** ----- BONUS TASK 5 (Short pause before the computer moves) -----
     * Cancels a computer move that is still waiting. Otherwise a click on "New game" during the pause
     * would put a symbol for the old game onto the new board.
     **/
    private void cancelComputerMove() {
        // Stop the timer
        // Calling a method on null would crash with a NullPointerException, so null is checked first.
        if (computerTimer != null) {   // null = no pause started yet
            computerTimer.stop();
        }

        // Allow clicks again
        computerThinking = false;
    }

    /** ----- BONUS TASK 1 (Highlight the winning line) -----
     * Returns the three cell numbers of the winning line (e.g. {0, 4, 8}), or null if nobody has won.
     * Uses the same sum check as isGameFinished.
     * static: the method needs no game object. The return type int[] is an array of numbers.
     **/
    public static int[] findWinningLine(int[] cells) {
        // Check all eight winning combinations
        // for-each loop: "line" is one winning line after the other, e.g. {0, 1, 2}.
        for (int[] line : WIN_LINES) {
            int sum = cells[line[0]] + cells[line[1]] + cells[line[2]];
            if (sum == 3 * PLAYER_X || sum == 3 * PLAYER_O) {
                return line;
            }
        }
        return null;   // null = no object
    }

    /** ----- BONUS TASK 1 (Highlight the winning line) -----
     * Colours the winning line in the window.
     **/
    private void showWinningLine() {
        // Find the winning line
        int[] line = findWinningLine(board);

        // Highlight it
        if (line != null) {   // null after a draw
            view.highlightCells(line);
        }
    }

    /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
     * Switches to the next level: Easy -> Medium -> Hard -> Easy -> ...
     * No new game is started, so the level can be changed during a game.
     **/
    public void toggleDifficulty() {
        // Go to the next level
        // "%" is the remainder of a division: 1 % 3 = 1, 2 % 3 = 2, 3 % 3 = 0.
        level = (level + 1) % 3;   // counts 0, 1, 2, 0, 1, 2, ...

        // Pass the level to the computer player
        computer.setLevel(level);

        // Show the level under the heading
        updateTitle();
    }

    /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
     * Returns the name of the active level, for the button and the line under the heading.
     **/
    public String getLevelName() {
        if (level == ComputerPlayer.HARD) {
            return "Hard";
        }
        if (level == ComputerPlayer.MEDIUM) {
            return "Medium";
        }
        return "Easy";
    }

    /** ----- BONUS TASK 4 (Who starts against the computer) -----
     * Switches who makes the first move. Human and computer swap symbols, and the score is counted per symbol, so the score is reset.
     **/
    public void toggleStarter() {
        // Switch the starter
        computerStarts = !computerStarts;   // "!" flips a boolean: true becomes false, false becomes true

        // Reset the score and start a new game
        resetScore();
        newGame();
    }

    /** ----- BONUS TASK 4 (Who starts against the computer) -----
     * Returns who starts, for the text on the button.
     **/
    public boolean isComputerStarting() {
        return computerStarts;
    }

    /** ----- BONUS TASK 3 (Scoreboard) -----
     * Sets the score back to 0 : 0.
     **/
    private void resetScore() {
        // Reset the three counters
        xWins = 0;
        oWins = 0;
        draws = 0;

        // Show the score
        view.showScore(xWins, oWins, draws);
    }

    /**
     * check game over
     * */
    /** ----- MAIN TASK 2b (Check game over) -----
     * Checks the board of the running game. The check itself is in the method below, so it can also be used on any other board.
     * Both methods have the same name but different parameters (method overloading).
     * Java picks the right one by the arguments of the call.
     **/
    public static int isGameFinished() {
        return isGameFinished(board);
    }

    /** ----- MAIN TASK 2b (Check game over) -----
     * Checks a board (9 cells) and returns PLAYER_X, PLAYER_O, DRAW or UNDECIDED.
     * Process: X is 1, O is -1, empty is 0. The three cells of each winning line are added:
     * X + X + X =  3   -> X has won
     * O + O + O = -3   -> O has won
     * Every other combination gives a sum between -2 and 2.
     **/
    public static int isGameFinished(int[] cells) {
        // Check all eight winning combinations
        // for-each loop: "line" is one winning line after the other, e.g. {0, 1, 2}.
        // A "return" inside the loop ends the whole method at once.
        for (int[] line : WIN_LINES) {
            int sum = cells[line[0]] + cells[line[1]] + cells[line[2]];
            if (sum == 3 * PLAYER_X) {    //sum is 3
                return PLAYER_X;
            }
            if (sum == 3 * PLAYER_O) {    //sum is -3
                return PLAYER_O;
            }
        }

        // No winner: look for an empty cell
        for (int cell : cells) {
            if (cell == EMPTY) {
                return UNDECIDED;
            }
        }

        // No winner and the board is full
        return DRAW;
    }

    /**
     * save a game state
     */
    /** 28.11.2026
     * Samia Tasnim
     * ----- MAIN TASK 4 (Save and load games) -----
     * Called by Board.chooseFile(...) after "Save game" is clicked and a file is chosen.
     * TicTacToeFileIO.save(...) writes the nine cells into a text file, e.g. "1 0 -1 0 1 0 0 0 0".
     * If writing fails, the IOException goes back to Board.chooseFile, which shows the error.
     * "throws IOException" means: a file error is not handled here but passed on to the caller.
     **/
    public void saveGame(String filename) throws IOException {
        // Write the board to the file
        // save is a static method, so it is called on the class name TicTacToeFileIO.
        TicTacToeFileIO.save(filename, board);
    }

    /**
     * load a game state
     */
    /** ----- MAIN TASK 4 (Save and load games) -----
     * Called by Board.chooseFile(...) after "Load game" is clicked and a file is chosen.
     * Process: read the file, copy the cells into the board, show them, 
     * then rebuild the rest of the game state, because the file holds only the nine cells.
     **/
    public void loadGame(String filename) throws IOException {
        // Read the file (a wrong file throws an IOException here, the running game stays unchanged)
        int[] loaded = TicTacToeFileIO.load(filename);

        /** ----- BONUS TASK 5 (Short pause before the computer moves) ----- **/
        // Cancel a computer move that is still waiting for the old game
        cancelComputerMove();

        /** ----- MAIN TASK 4 (Save and load games), continued ----- **/
        // Clear the window
        view.clear();

        // Copy the loaded cells into the board, show them, count the X's and O's
        // Classic for loop, because the index i is needed for both arrays.
        int countX = 0;
        int countO = 0;
        for (int i = 0; i < board.length; i++) {
            board[i] = loaded[i];            // game data
            view.setCell(i, loaded[i]);      // window
            if (loaded[i] == PLAYER_X) {
                countX++;
            } else if (loaded[i] == PLAYER_O) {
                countO++;
            }
        }

        // Rebuild the game state
        movesPlayed = countX + countO;                               // every symbol was one move
        currentPlayer = (countX == countO) ? PLAYER_X : PLAYER_O;    // X starts: equal counts -> X is next
        gameOver = isGameFinished() != UNDECIDED;                    // the comparison gives true or false

        // Refresh the status text
        updateTitle();

        /** ----- BONUS TASK 1 (Highlight the winning line) ----- **/
        // Colour the winning line if the loaded game was already won
        showWinningLine();

        /** ----- MAIN TASK 4 (Save and load games), continued ----- **/
           // Let the computer move if the loaded game stops at its turn
        letComputerMove();
    }

    /******************************************************/
    /***** No changes necessary from this point onward ****/
    /******************************************************/

    /** constructor */
    public TicTacToe() {
        view = new Board(this);
        view.setVisible(true);
        updateTitle();
    }

    /** useful getters */
    public int getCell(int position) {
    		return board[position];
    	}
    public int getCurrentPlayer() {
    		return currentPlayer;
    	}
    public int getOpponent(int player) {
    		return -player;
    	}

    /** start a new game */
    public void newGame() {
        /** ----- BONUS TASK 5 (Short pause before the computer moves) ----- **/
        // Cancel a computer move that is still waiting for the old game
        cancelComputerMove();

        java.util.Arrays.fill(board, EMPTY);
        currentPlayer = PLAYER_X;
        movesPlayed = 0;
        gameOver = false;
        view.clear();
        updateTitle();

        /** ----- BONUS TASK 4 (Who starts against the computer) ----- **/
        // Let the computer make the first move if it starts
        letComputerMove();
    }

    /** switch computer mode */
    public void toggleComputer() {
        computerEnabled = !computerEnabled;

        /** ----- BONUS TASK 3 (Scoreboard) -----
         * A different opponent means a new competition.
         **/
        // Reset the score
        resetScore();

        newGame();
    }

    /** update the string above the fields */
    private void updateTitle() {
        String mode = computerEnabled ? "Human vs computer" : "Two players";
        String state = gameOver ? isGameFinished() == DRAW ? "The game is a draw."
                : (isGameFinished() == PLAYER_X ? "X" : "O") + " wins!" : (currentPlayer == PLAYER_X ? "X's turn" : "O's turn");
        view.setTitle("Tic Tac Toe - " + mode);

        /** ----- BONUS TASK 5 (Short pause before the computer moves) -----
         * Explains to the player why clicks do nothing during the pause.
         **/
        // Replace the status text during the pause
        if (computerThinking) {
            state = "Computer is thinking...";
        }
        view.showStatus(state, computerEnabled);

        /** ----- BONUS TASK 3 (Scoreboard) -----
         * The names show whose wins are counted on each tile.
         **/
        // Name the two outer tiles of the scoreboard
        if (!computerEnabled) {
            view.showScoreNames("PLAYER X", "PLAYER O");
        } else if (computerStarts) {
            view.showScoreNames("COMPUTER (X)", "YOU (O)");
        } else {
            view.showScoreNames("YOU (X)", "COMPUTER (O)");
        }

        /** ----- BONUS TASKS 2 and 4 (Difficulty levels, Who starts) -----
         * Example: "VS COMPUTER (HARD) - YOU ARE X".
         **/
        // Show the level and the human's symbol under the heading
        if (computerEnabled) {
            String levelName = getLevelName().toUpperCase();   // "Hard" becomes "HARD"
            String human = computerStarts ? "O" : "X";   // the starting side plays X
            view.showModeText("VS COMPUTER (" + levelName + ") - YOU ARE " + human);
        }
    }

    /** the main method starts the game */
    public static void main(String[] args) {
    		EventQueue.invokeLater(TicTacToe::new);
    	}
}
