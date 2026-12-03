import java.util.Random;

/**
 * Realizes a computer player
 */
public class ComputerPlayer {

    /** ----- MAIN TASK 3 (Add a computer player) -----
     * Random generator for choosing a random empty cell. Also used by BONUS TASK 2.
     * "new Random()" creates the object once, it is reused for every move.
     **/
    private final Random random = new Random();

    /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
     * The strategy of MAIN TASK 3 is easy to beat, so there are two stronger levels:
     *   Easy   = strategy of MAIN TASK 3 (win, block, otherwise random)
     *   Medium = sometimes the perfect move, sometimes the Easy strategy
     *   Hard   = always the perfect move, cannot be beaten
     * The levels are named numbers, because "level == HARD" is easier to read than "level == 2".
     * public static final = a constant: belongs to the class, usable everywhere, value never changes.
     **/
    public static final int EASY = 0;
    public static final int MEDIUM = 1;
    public static final int HARD = 2;

    private int level = EASY;

    /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
     * Sets the level. Called by the game when the "Level" button is clicked.
     **/
    public void setLevel(int level) {
        this.level = level;   // this.level is the field, level is the parameter
    }

    /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
     * Returns a move that can never lose. Used by Hard for every move and by Medium for some moves.
     * Process: every empty cell is tried on a copy of the board and scored with minimax(...).
     * One of the cells with the best score is returned.
     **/
    private int unbeatableMove(TicTacToe game) {
        // Copy the board, because the real board must not be changed
        // getCell is used, because the board is private in TicTacToe.
        int[] cells = new int[9];
        for (int i = 0; i < 9; i++) {
            cells[i] = game.getCell(i);
        }

        int me = game.getCurrentPlayer();
        int bestScore = Integer.MIN_VALUE;   // smallest possible int, so the first score is always better
        int[] bestMoves = new int[9];
        int count = 0;

        // Try every empty cell and score it, for loop for iteration over all 9 cells
        for (int position = 0; position < 9; position++) {
            if (cells[position] != TicTacToe.EMPTY) {
                continue;   // "continue" skips the rest of this round and goes on with the next cell
            }

            cells[position] = me;                      // try the move on the copy
            int score = minimax(cells, -me, me, 1);    // how does the game end from here?
            cells[position] = TicTacToe.EMPTY;         // take the move back

            // Remember all cells with the best score
            if (score > bestScore) {                   //better than all moves before
                bestScore = score;
                count = 0;
            }
            if (score == bestScore) {
                bestMoves[count] = position;
                count++;
            }
        }

        // Pick one of the best cells at random, so the games are not always the same
        if (count == 0) {
            return -1;
        }
        return bestMoves[random.nextInt(count)];   // nextInt(count) gives a random number from 0 to count - 1
    }

    /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
     * The minimax algorithm. Scores a position from the computer's point of view ("me"):
     *   positive = the computer wins, 0 = draw, negative = the computer loses.
     * Process: if the game is over, the score is returned directly. 
     * Otherwise every possible next move is tried by calling this method again (recursion).
     * On the computer's turn the maximum score is taken, on the opponent's turn the minimum score, because the opponent is assumed to play perfectly.
     * Parameters: cells = the tested board, playerToMove = whose turn it is in this position,
     * me = the computer's symbol, depth = number of moves looked ahead.
     **/
    private int minimax(int[] cells, int playerToMove, int me, int depth) {
        // Return the score if the game is over
        int result = TicTacToe.isGameFinished(cells);
        if (result == me) {
            return 10 - depth;    // the computer wins, a quick win is worth more
        }
        if (result == -me) {
            return depth - 10;    // the opponent wins, a late defeat is less bad
        }
        if (result == TicTacToe.DRAW) {
            return 0;
        }

        boolean myTurn = (playerToMove == me);
        // "condition ? a : b" (short if/else) The start value is the worst possible score for the side to move.
        int best = myTurn ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        // Try every possible next move
        for (int position = 0; position < 9; position++) {
            if (cells[position] != TicTacToe.EMPTY) {
                continue;
            }

            cells[position] = playerToMove;
            int score = minimax(cells, -playerToMove, me, depth + 1);   // recursion: the method calls itself
            cells[position] = TicTacToe.EMPTY;

            // Keep the maximum on the computer's turn, the minimum on the opponent's turn
            if (myTurn) {
                best = Math.max(best, score);   // Math.max returns the larger of two numbers
            } else {
                best = Math.min(best, score);   // Math.min returns the smaller of two numbers
            }
        }
        return best;
    }

    /**
     * Return a winning cell or -1 if none exists.
     */
    /** ----- MAIN TASK 3 (Add a computer player) -----
     * Looks for an empty cell where "player" would win immediately.
     * Process: X is 1 and O is -1, so a line is won when its three cells add up to 3 * player.
     * For an empty cell, (sum of the line now) + player is the sum after the move.
     * Example for X: the other two cells are X and X -> sum = 2, and 2 + 1 == 3 -> this cell wins.
     * The return value -1 is the signal for "nothing found", because -1 is no valid cell number.
     **/
    public int winInOneMove(TicTacToe game, int player) {
        // Go through all cells
        for (int position = 0; position < 9; position++) {

            // Skip occupied cells
            if (game.getCell(position) != TicTacToe.EMPTY) {
                continue;
            }

            // Check all winning lines that contain this cell
            // Nested loop: for every cell, all eight lines are looked at.
            // "&&" means AND: the condition is true only if the cell is none of the three cells of the line.
            for (int[] line : TicTacToe.WIN_LINES) {

                if (line[0] != position && line[1] != position && line[2] != position) {
                    continue;   // this line does not contain the cell
                }

                int sum = game.getCell(line[0]) + game.getCell(line[1]) + game.getCell(line[2]);

                if (sum + player == 3 * player) {   // the line would be complete after the move
                    return position;
                }
            }
        }

        // No winning cell found
        return -1;
    }

    /**
     * Return a legal cell, or -1 when the game is over.
     */
    /** 24.11.2026
     * Samia Tasnim
     *  ----- MAIN TASK 3 (Add a computer player) -----
     * Strategy from the task sheet, in this order: win in one move, block the opponent, random empty cell.
     * Winning comes before blocking, because after a win the opponent gets no more moves.
     **/
    public int bestMove(TicTacToe game) {
        // Return -1 if the game is over
        if (TicTacToe.isGameFinished() != TicTacToe.UNDECIDED) {
            return -1;
        }

        /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
         * Hard always plays the perfect move. Medium plays it in about 60% of its moves and uses the
         * strategy of MAIN TASK 3 otherwise. Easy only uses the strategy of MAIN TASK 3.
         **/
        // Hard: play the perfect move
        if (level == HARD) {
            return unbeatableMove(game);
        }

        // Medium: play the perfect move in about 60% of the moves
        if (level == MEDIUM && random.nextInt(100) < 60) {   // random number from 0 to 99
            return unbeatableMove(game);
        }

        /** ----- MAIN TASK 3 (Add a computer player), continued ----- **/
        int me = game.getCurrentPlayer();
        int opponent = game.getOpponent(me);

        // Win in one move if possible
        int move = winInOneMove(game, me);
        if (move != -1) {   // -1 would mean: no such cell exists
            return move;
        }

        // Otherwise block the opponent's winning cell
        // The same method is called again, only with the other player.
        move = winInOneMove(game, opponent);
        if (move != -1) {
            return move;
        }

        // Otherwise collect all empty cells
        // The array has room for all 9 cells, count tells how many places are really used.
        int[] emptyCells = new int[9];
        int count = 0;
        for (int position = 0; position < 9; position++) {
            if (game.getCell(position) == TicTacToe.EMPTY) {
                emptyCells[count] = position;
                count++;
            }
        }

        if (count == 0) {
            return -1;
        }

        // Pick one of them at random
        return emptyCells[random.nextInt(count)];
    }
}
