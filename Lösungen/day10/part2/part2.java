import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class part2 {

    public static void main(String[] args) {
        List<String> mapLines = new ArrayList<>();
        try {
            // Adjust the file path if required
            File file = new File("f:\\uni\\bachelor projekt\\day10\\input.txt");
            if (!file.exists()) {
                file = new File("input.txt"); // Fallback for local testing
            }
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    mapLines.add(line);
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred trying to read the file.");
            e.printStackTrace();
            return;
        }

        int rows = mapLines.size();
        if (rows == 0) return;
        int cols = mapLines.get(0).length();
        int[][] map = new int[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = mapLines.get(r).charAt(c);
                if (ch >= '0' && ch <= '9') {
                    map[r][c] = ch - '0';
                } else {
                    map[r][c] = -1; // Impassable
                }
            }
        }

        // Use a memoization table to store the number of valid paths from a given cell
        // -1 indicates the cell hasn't been evaluated yet
        int[][] memo = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                memo[r][c] = -1;
            }
        }

        int totalRating = 0;
        
        // Find all '0's (trailheads) and sum their ratings
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (map[r][c] == 0) {
                    totalRating += dfs(map, r, c, rows, cols, memo);
                }
            }
        }

        System.out.println("The sum of the ratings of all trailheads is: " + totalRating);
    }

    private static int dfs(int[][] map, int r, int c, int rows, int cols, int[][] memo) {
        // If we've already calculated the number of paths from this cell, return it
        if (memo[r][c] != -1) {
            return memo[r][c];
        }

        // Base case: If we successfully reached a '9', this counts as 1 valid trail
        if (map[r][c] == 9) {
            memo[r][c] = 1;
            return 1;
        }

        int paths = 0;
        int currentHeight = map[r][c];

        // Directions: Up, Down, Left, Right
        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        for (int i = 0; i < 4; i++) {
            int nr = r + dr[i];
            int nc = c + dc[i];
            
            // Check bounds and if the next step increases the height by exactly 1
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                if (map[nr][nc] == currentHeight + 1) {
                    paths += dfs(map, nr, nc, rows, cols, memo);
                }
            }
        }

        // Cache the result for this cell
        memo[r][c] = paths;
        return paths;
    }
}