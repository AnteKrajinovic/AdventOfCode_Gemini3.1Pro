import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class pytojava {
    public static void main(String[] args) {
        solve("input.txt");
    }

    public static void solve(String inputFile) {
        try {
            // Read lines from the file
            List<String> lines = Files.readAllLines(Paths.get(inputFile));
            if (lines.isEmpty()) return;

            int rows = lines.size();
            int cols = lines.get(0).length();
            char[][] grid = new char[rows][cols];

            int r = -1;
            int c = -1;
            int dirIdx = 0;

            // Initialize grid and find the guard's starting position
            for (int i = 0; i < rows; i++) {
                grid[i] = lines.get(i).toCharArray();
                for (int j = 0; j < cols; j++) {
                    if (grid[i][j] == '^' || grid[i][j] == '>' || grid[i][j] == 'v' || grid[i][j] == '<') {
                        r = i;
                        c = j;
                        if (grid[i][j] == '^') dirIdx = 0;
                        else if (grid[i][j] == '>') dirIdx = 1;
                        else if (grid[i][j] == 'v') dirIdx = 2;
                        else if (grid[i][j] == '<') dirIdx = 3;
                        
                        // Treat the starting position as an empty space
                        grid[i][j] = '.';
                    }
                }
            }

            if (r == -1) {
                System.out.println("Guard not found on the map!");
                return;
            }

            // Directions: (d_row, d_col)
            // 0 = up, 1 = right, 2 = down, 3 = left
            int[][] directions = { {-1, 0}, {0, 1}, {1, 0}, {0, -1} };

            // Use a Set to store visited coordinates as "row,col"
            Set<String> visited = new HashSet<>();
            visited.add(r + "," + c);

            while (true) {
                // Calculate next position
                int nr = r + directions[dirIdx][0];
                int nc = c + directions[dirIdx][1];

                // Check if the guard leaves the mapped area
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                    break;
                }

                // Check for obstacle
                if (grid[nr][nc] == '#') {
                    // Turn right
                    dirIdx = (dirIdx + 1) % 4;
                } else {
                    // Step forward
                    r = nr;
                    c = nc;
                    visited.add(r + "," + c);
                }
            }

            System.out.println("Distinct positions visited: " + visited.size());

        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }
}