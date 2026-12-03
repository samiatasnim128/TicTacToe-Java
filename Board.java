import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Represents the game board GUI as a 3x3 grid of buttons
 * and handles button clicks to execute game moves
 */
public class Board extends JFrame {

	// constants
	private final CellButton[] cells = new CellButton[9];
    private final TicTacToe game;
    private final JLabel status = new JLabel("X's turn", SwingConstants.CENTER);
    private final JLabel modeLabel = new JLabel("TWO PLAYERS", SwingConstants.CENTER);
    private final Color background = new Color(15, 23, 42);
    private final Color surface = new Color(30, 41, 59);
    private final Color border = new Color(51, 65, 85);
    private final Color muted = new Color(148, 163, 184);
    private final Color xColor = new Color(122, 184, 0);
    private final Color oColor = new Color(251, 191, 36);

    /** ----- BONUS TASK 1 (Highlight the winning line) -----
     * Set background colour of the three winning cells.
     **/
    private final Color winColor = new Color(30, 64, 110);

    /** ----- BONUS TASK 3 (Scoreboard) -----
     * Labels of the scoreboard. Three tiles: [ X's wins ]  [ draws ]  [ O's wins ]
     * Each tile has a name and a number. One more label shows the number of games played.
     * Declared as fields, because their text changes after every game.
     * A JLabel is a piece of text in the window.
     **/
    private final JLabel xName = new JLabel("PLAYER X", SwingConstants.CENTER);
    private final JLabel oName = new JLabel("PLAYER O", SwingConstants.CENTER);
    private final JLabel xNumber = new JLabel("0", SwingConstants.CENTER);
    private final JLabel drawNumber = new JLabel("0", SwingConstants.CENTER);
    private final JLabel oNumber = new JLabel("0", SwingConstants.CENTER);
    private final JLabel gamesPlayed = new JLabel("Games played: 0", SwingConstants.CENTER);

    /** ----- BONUS TASK 3 (Scoreboard) -----
     * Builds one tile: name in the first row, number in the second.
     * Called three times, because the tiles differ only in name, number and colour.
     * A JPanel is a container that holds other parts of the window.
     * The return type JPanel means the method hands back the finished tile.
     **/
    private JPanel scoreTile(JLabel name, JLabel number, Color numberColor) {
        // Create the tile with two rows
        JPanel tile = new JPanel(new GridLayout(2, 1, 0, 2));   // 2 rows, 1 column
        tile.setBackground(surface);
        tile.setBorder(new CompoundBorder(new LineBorder(border, 1, true), new EmptyBorder(8, 6, 8, 6)));

        // Style the name and the number
        name.setForeground(muted);
        name.setFont(new Font("SansSerif", Font.BOLD, 11));
        number.setForeground(numberColor);
        number.setFont(new Font("SansSerif", Font.BOLD, 24));

        // Put both into the tile
        tile.add(name);
        tile.add(number);
        return tile;
    }

    /** ----- BONUS TASK 3 (Scoreboard) -----
     * Writes the names on the two outer tiles, for example, "YOU (X)" and "COMPUTER (O)".
     * The names come from the game, because only the game knows the mode and who plays which symbol.
     **/
    public void showScoreNames(String nameOfX, String nameOfO) {
        xName.setText(nameOfX);
        oName.setText(nameOfO);
    }

    /** ----- BONUS TASK 1 (Highlight the winning line) -----
     * Marks the three cells of the winning line, so it is visible where the game was won.
     * "line" holds the three cell numbers, for example, {2, 4, 6} for an anti-diagonal win.
     **/
    public void highlightCells(int[] line) {
        // Give each winning cell a new background and a thicker white frame
        // for-each loop: runs once for each of the three cell numbers in "line".
        for (int position : line) {
            cells[position].setBackground(winColor);
            cells[position].setBorder(new LineBorder(Color.WHITE, 3, true));
        }
    }

    /** ----- BONUS TASK 3 (Scoreboard) -----
     * Displays the score. The counting is done in the game, the window only shows it.
     **/
    public void showScore(int xWins, int oWins, int draws) {
        // Show the three counters
        // String.valueOf turns a number into text, because a label needs a String.
        xNumber.setText(String.valueOf(xWins));
        drawNumber.setText(String.valueOf(draws));
        oNumber.setText(String.valueOf(oWins));

        // Show the number of games played
        gamesPlayed.setText("Games played: " + (xWins + oWins + draws));   // every game ends in one of the three
    }

    /** ----- BONUS TASKS 2 and 4 (Difficulty levels, Who starts) -----
     * Replaces the grey line under the heading, e.g. "VS COMPUTER (HARD) - YOU ARE X".
     **/
    public void showModeText(String text) {
        modeLabel.setText(text);
    }


    /**
     * Mark a position (cell) with a player (X or O)
     */
    /** 17.11.2026
     *  Samia Tasnim
     * ----- MAIN TASK 1 (Display a move) -----
     * Shows the symbol of "player" on the button cells[position]. The buttons are numbered from 0 to 8:
     *     0 | 1 | 2
     *     3 | 4 | 5
     *     6 | 7 | 8
     * Process: the game stores players as numbers (PLAYER_X = 1, PLAYER_O = -1), but a button needs text.
     * The number is translated into a symbol and a colour.
     * void means the method returns nothing. cells is an array, cells[position] is one button of it.
     **/
    public void setCell(int position, int player) {
        // Validate the position (a wrong index would crash with an ArrayIndexOutOfBoundsException)
        // return leaves the method early, the rest of the code is skipped.
        if (position < 0 || position >= cells.length) {
            return;
        }

        // Set the symbol and its colour
        // if / else if / else: exactly one branch runs.
        // TicTacToe.PLAYER_X is a constant of the class TicTacToe, so the class name is written in front.
        if (player == TicTacToe.PLAYER_X) {
            cells[position].setForeground(xColor);   // green
            cells[position].setLabel("X");
        } else if (player == TicTacToe.PLAYER_O) {
            cells[position].setForeground(oColor);   // yellow
            cells[position].setLabel("O");
        } else {
            cells[position].setLabel("");    // EMPTY, needed when a game is loaded (MAIN TASK 4)
        }
    }

    /******************************************************/
    /***** No changes necessary from this point onward ****/
    /******************************************************/

    /** Constructor */
    public Board(TicTacToe game) {
        super("Tic Tac Toe");
        this.game = game;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(background);
        root.setBorder(new EmptyBorder(26, 28, 26, 28));
        setContentPane(root);

        JPanel header = new JPanel(new GridLayout(3, 1, 0, 5));
        header.setOpaque(false);
        JLabel heading = new JLabel("TIC TAC TOE", SwingConstants.CENTER);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 29));
        modeLabel.setForeground(muted);
        modeLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        status.setForeground(new Color(226, 232, 240));
        status.setFont(new Font("SansSerif", Font.PLAIN, 16));
        header.add(heading);
        header.add(modeLabel);
        header.add(status);

        /** ----- BONUS TASK 3 (Scoreboard) -----
         * The scoreboard is placed between the header and the board.
         * The top of the window holds only one part, which used to be the header. So header and scoreboard go into a new panel "top".
         **/
        // Put the three tiles side by side, numbers in the colours of the symbols
        JPanel tiles = new JPanel(new GridLayout(1, 3, 10, 0));   // 1 row, 3 columns
        tiles.setOpaque(false);
        tiles.add(scoreTile(xName, xNumber, xColor));
        tiles.add(scoreTile(new JLabel("DRAWS", SwingConstants.CENTER), drawNumber, Color.WHITE));
        tiles.add(scoreTile(oName, oNumber, oColor));

        // Build the scoreboard: tiles on top, "Games played" line below
        gamesPlayed.setForeground(muted);
        gamesPlayed.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel scoreboard = new JPanel(new BorderLayout(0, 6));
        scoreboard.setOpaque(false);
        scoreboard.add(tiles, BorderLayout.CENTER);
        scoreboard.add(gamesPlayed, BorderLayout.SOUTH);

        // Place header and scoreboard together at the top of the window
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(header, BorderLayout.CENTER);
        top.add(scoreboard, BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 3, 10, 10));
        grid.setBackground(background);
        for (int i = 0; i < cells.length; i++) {
            final int position = i;
            CellButton cell = new CellButton();
            cell.setFont(new Font("SansSerif", Font.BOLD, 64));
            cell.setForeground(xColor);
            cell.setBackground(surface);
            cell.setOpaque(true);
            cell.setFocusPainted(false);
            cell.setBorder(new LineBorder(border, 1, true));
            cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cell.addActionListener(e -> game.makeMove(position));
            cells[i] = cell;
            grid.add(cell);
        }
        root.add(grid, BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(3, 2, 10, 10));   // BONUS TASKS 2 and 4: 3 rows, was 2
        controls.setOpaque(false);
        JButton restart = control("New game");
        restart.addActionListener(e -> game.newGame());
        JButton mode = control("Switch mode");
        mode.addActionListener(e -> game.toggleComputer());
        JButton save = control("Save game");
        save.addActionListener(e -> chooseFile(false));
        JButton load = control("Load game");
        load.addActionListener(e -> chooseFile(true));
        controls.add(restart);
        controls.add(mode);

        /**
         * 29.11.2026
         * Samia Tasnim
         * ----- MAIN TASK 4 (Save and load games) -----
         * The framework creates the "Save game" and "Load game" buttons and connects them to chooseFile(...), but never adds them to the window.
         **/
        // Add the two buttons to the button panel
        controls.add(save);
        controls.add(load);

        /** ----- BONUS TASK 2 (Difficulty levels: Easy, Medium, Hard) -----
         * One button steps through the levels: Easy -> Medium -> Hard -> Easy -> ...
         **/
        // Create the level button: a click switches the level and updates the button text
        // "e -> { ... }" is a lambda: the code in the braces runs on every click of the button.
        JButton level = control("Level: Easy");
        level.addActionListener(e -> {
            game.toggleDifficulty();
            level.setText("Level: " + game.getLevelName());
        });

        /** ----- BONUS TASK 4 (Who starts against the computer) -----
         * One button switches who makes the first move.
         **/
        // Create the starter button: a click switches the starter and updates the button text
        // "condition ? a : b" is a short if/else: a if the condition is true, otherwise b.
        JButton starter = control("First move: You");
        starter.addActionListener(e -> {
            game.toggleStarter();
            starter.setText(game.isComputerStarting() ? "First move: Computer" : "First move: You");
        });

        /** ----- BONUS TASKS 2 and 4 (Difficulty levels, Who starts) ----- **/
        // Add the two new buttons to the button panel
        controls.add(level);
        controls.add(starter);

        root.add(controls, BorderLayout.SOUTH);

        /** ----- BONUS TASKS 2, 3 and 4 (Difficulty levels, Scoreboard, Who starts) -----
         * The window is taller than in the framework, to fit the scoreboard and the extra row of buttons.
         **/
        // Set the window size, limited to the free height of the screen
        setMinimumSize(new Dimension(380, 660));
        int room = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
        setSize(490, Math.min(780, room));   // Math.min returns the smaller of two numbers
        setLocationRelativeTo(null);
    }

    /** Set up the control buttons */
    private JButton control(String title) {
        JButton button = new JButton(title);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(51, 65, 85));
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(13, 8, 13, 8));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** Update the visible game status without changing the model */
    public void showStatus(String message, boolean computerEnabled) {
        status.setText(message);
        modeLabel.setText(computerEnabled ? "VS COMPUTER" : "TWO PLAYERS");
    }

    /** choose a file to be loaded */
    private void chooseFile(boolean loading) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("game.txt"));
        int answer = loading ? chooser.showOpenDialog(this) : chooser.showSaveDialog(this);
        if (answer != JFileChooser.APPROVE_OPTION) return;
        try {
            String path = chooser.getSelectedFile().getPath();
            if (loading) game.loadGame(path); else game.saveGame(path);
        } catch (java.io.IOException ex) {
            /** ----- BONUS TASK 6 (Show file errors in a pop-up) -----
             * Replaces the original line: System.out.println("File operation failed: " + ex.getMessage());
             * That line prints to the console, which a player never sees.
             * try / catch: if the code in "try" throws an IOException, the "catch" block runs and the program does not crash. "ex" is the error object.
             **/
            // Show the error in a message window
            // "\n" inside a text to start a new line.
            String action = loading ? "load" : "save";
            JOptionPane.showMessageDialog(this,
                    "Could not " + action + " the game:\n" + ex.getMessage(),   // ex.getMessage() = what went wrong
                    "File problem",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** clear the field */
    public void clear() {
        for (CellButton cell : cells) {
            cell.setLabel("");

            /** ----- BONUS TASK 1 (Highlight the winning line) -----
             * Otherwise the old winning line would stay coloured in the new game.
             **/
            // Give the cell its normal background and thin frame back
            cell.setBackground(surface);
            cell.setBorder(new LineBorder(border, 1, true));
        }
    }

    /** just a small adapter */
    private static final long serialVersionUID = 1L;
    private static class CellButton extends JButton {
        private static final long serialVersionUID = 1L;
		CellButton() { super(""); }
        public void setLabel(String label) { setText(label); }
    }
}
