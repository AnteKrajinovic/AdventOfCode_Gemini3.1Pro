import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class part2 {
    public static void main(String[] args) {
        try {
            // 1. Read the word search grid from the input file
            List<String> lines = Files.readAllLines(Path.of("input.txt"));
            if (lines.isEmpty()) return;
            
            // Convert to 2D char array
            char[][] grid = new char[lines.size()][];
            for (int i = 0; i < lines.size(); i++) {
                grid[i] = lines.get(i).toCharArray();
            }

            int rows = grid.length;
            int cols = grid[0].length;
            int count = 0;

            // 2. Iterate through the grid.
            // We start at index 1 and stop at length - 1, ignoring the outermost edges.
            // An 'X' needs space on all sides, so an 'A' on the edge can never form an X-MAS.
            for (int r = 1; r < rows - 1; r++) {
                for (int c = 1; c < cols - 1; c++) {
                    
                    // The center of the X must always be 'A'
                    if (grid[r][c] == 'A') {
                        
                        // Grab the four diagonal corners
                        char tl = grid[r - 1][c - 1]; // Top-Left
                        char br = grid[r + 1][c + 1]; // Bottom-Right
                        char tr = grid[r - 1][c + 1]; // Top-Right
                        char bl = grid[r + 1][c - 1]; // Bottom-Left
                        
                        // Check if the first diagonal (Top-Left to Bottom-Right) is valid (MAS or SAM)
                        boolean validDiag1 = (tl == 'M' && br == 'S') || (tl == 'S' && br == 'M');
                        
                        // Check if the second diagonal (Top-Right to Bottom-Left) is valid (MAS or SAM)
                        boolean validDiag2 = (tr == 'M' && bl == 'S') || (tr == 'S' && bl == 'M');
                        
                        // If both diagonals form MAS/SAM intersecting at 'A', we found an X-MAS!
                        if (validDiag1 && validDiag2) {
                            count++;
                        }
                    }
                }
            }

            // 3. Print the final result
            System.out.println("Total X-MAS count: " + count);

        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }
}