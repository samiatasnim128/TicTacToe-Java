import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

/** 
 * Complete file utility
 * Format: nine space-separated integers: 1, -1 or 0. 
 */
public class TicTacToeFileIO {
	
	/** save to a file */
    public static void save(String filename, int[] board) throws IOException {
        validate(board);
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            if (i > 0) text.append(' ');
            text.append(board[i]);
        }
        text.append(System.lineSeparator());
        Files.write(Paths.get(filename), text.toString().getBytes(StandardCharsets.UTF_8));
    }
    
    /** load from a file */
    public static int[] load(String filename) throws IOException {
        String text = new String(Files.readAllBytes(Paths.get(filename)), StandardCharsets.UTF_8).trim();
        String[] parts = text.split("\\s+");
        if (parts.length != 9) throw new IOException("Expected exactly nine cells.");
        int[] result = new int[9];
        try {
            for (int i = 0; i < 9; i++) result[i] = Integer.parseInt(parts[i]);
        } catch (NumberFormatException e) {
            throw new IOException("Cells must be integers.", e);
        }
        validate(result);
        return result;
    }
    
    /** validate the board */
    private static void validate(int[] board) throws IOException {
        if (board == null || board.length != 9) throw new IOException("Expected nine cells.");
        for (int cell : board)
            if (cell != 0 && cell != 1 && cell != -1) throw new IOException("Invalid cell value.");
        if (!reachable(new int[9], 1, board, new HashSet<String>()))
            throw new IOException("This position cannot occur in a legal game.");
    }
    
    /** only explore moves present in the target; stop as soon as a game ends */
    /** ----- MAIN TASK 4 (Save and load games) -----
     * One line is changed. Original line: if (TicTacToe.isGameFinished() != TicTacToe.UNDECIDED) return false;
     * It checks the game on the screen instead of the position "state" tested by this method.
     * With it a finished game could not be saved, and nothing could be loaded after a game had ended.
     **/
    private static boolean reachable(int[] state, int player, int[] target, Set<String> seen) {
        if (java.util.Arrays.equals(state, target)) return true;
        // Check the tested position (MAIN TASK 4, changed line)
        if (TicTacToe.isGameFinished(state) != TicTacToe.UNDECIDED) return false;
        if (!seen.add(java.util.Arrays.toString(state))) return false;
        for (int i = 0; i < 9; i++) {
            if (state[i] == 0 && target[i] == player) {
                state[i] = player;
                boolean found = reachable(state, -player, target, seen);
                state[i] = 0;
                if (found) return true;
            }
        }
        return false;
    }
}
