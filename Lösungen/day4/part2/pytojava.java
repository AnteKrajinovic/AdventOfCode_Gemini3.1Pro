import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class pytojava {

    public static int solvePart2(String gridText) {
        // Parse the input into a 2D array of characters
        String[] lines = gridText.trim().split("\\r?\\n");
        if (lines.length == 0 || lines[0].isEmpty()) {
            return 0;
        }

        int rows = lines.length;
        int cols = lines[0].length();

        char[][] grid = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            grid[i] = lines[i].toCharArray();
        }

        int count = 0;

        // We only need to check the inner grid since an 'A' on the edge can't form an
        // 'X'
        for (int r = 1; r < rows - 1; r++) {
            for (int c = 1; c < cols - 1; c++) {
                if (grid[r][c] == 'A') {
                    // Grab the corners of the 3x3 block around the 'A'
                    char tl = grid[r - 1][c - 1]; // Top-Left
                    char br = grid[r + 1][c + 1]; // Bottom-Right
                    char tr = grid[r - 1][c + 1]; // Top-Right
                    char bl = grid[r + 1][c - 1]; // Bottom-Left

                    // Check main diagonal (Top-Left to Bottom-Right)
                    boolean validMain = (tl == 'M' && br == 'S') || (tl == 'S' && br == 'M');

                    // Check anti-diagonal (Top-Right to Bottom-Left)
                    boolean validAnti = (tr == 'M' && bl == 'S') || (tr == 'S' && bl == 'M');

                    // If both diagonals spell MAS (forwards or backwards), it's an X-MAS
                    if (validMain && validAnti) {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    public static void main(String[] args) {
        String exampleInput = """
                MMMSXXMASM
                MSAMXMSMSA
                AMXSXMAAMM
                MSAMASMSMX
                XMASAMXAMM
                XXAMMXXAMA
                SMSMSASXSS
                SAXAMASAAA
                MAMMMXMMMM
                MXMXAXMASX""";

        int result = solvePart2(exampleInput);
        System.out.println("An X-MAS appears " + result + " times.");

        // To run with your actual input from a file:
        try {
        String actualInput = Files.readString(Path.of("input.txt"));
        System.out.println(solvePart2(actualInput));
        } catch (IOException e) {
        e.printStackTrace();
        }
    }
}