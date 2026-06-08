import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class pytojava {

    static int[][] grid;
    static int rows;
    static int cols;
    // Memoization array: saves the number of paths from [r][c] to a '9'
    static long[][] memo;
    static int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public static void main(String[] args) {
        String inputFile = "input.txt";
        List<int[]> gridList = new ArrayList<>();

        // 1. Read the input file and construct the grid
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                int[] row = new int[line.length()];
                for (int i = 0; i < line.length(); i++) {
                    row[i] = line.charAt(i) - '0';
                }
                gridList.add(row);
            }
        } catch (IOException e) {
            System.err.println("Error reading " + inputFile + ": " + e.getMessage());
            return;
        }

        if (gridList.isEmpty()) {
            System.out.println("Grid is empty!");
            return;
        }

        rows = gridList.size();
        cols = gridList.get(0).length;
        grid = gridList.toArray(new int[0][0]);
        
        // 2. Initialize the memo array with -1 (meaning uncalculated)
        memo = new long[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                memo[r][c] = -1;
            }
        }

        long totalRating = 0;

        // 3. Start memoized DFS from every trailhead
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 0) {
                    totalRating += countDistinctTrails(r, c);
                }
            }
        }

        System.out.println("Total rating of all trailheads: " + totalRating);
    }

    // Helper method for DFS with memoization
    static long countDistinctTrails(int r, int c) {
        // If we already computed the paths from this cell, return the cached result
        if (memo[r][c] != -1) {
            return memo[r][c];
        }

        // Base case: reaching a peak counts as 1 valid trail
        if (grid[r][c] == 9) {
            memo[r][c] = 1;
            return 1;
        }

        long trailsFromHere = 0;
        int currentHeight = grid[r][c];

        // Check all 4 directions
        for (int[] dir : directions) {
            int nr = r + dir[0];
            int nc = c + dir[1];

            // Ensure neighbor is within grid bounds
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                // The slope must increase by exactly 1
                if (grid[nr][nc] == currentHeight + 1) {
                    trailsFromHere += countDistinctTrails(nr, nc);
                }
            }
        }

        // Cache the result for this cell before returning
        memo[r][c] = trailsFromHere;
        return trailsFromHere;
    }
}