import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Stack;

public class PyToJava {
    
    public static void main(String[] args) {
        solve();
    }

    public static void solve() {
        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get("input.txt"));
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
            return;
        }

        if (lines.isEmpty()) {
            return;
        }

        int rows = lines.size();
        int cols = lines.get(0).length();
        char[][] grid = new char[rows][cols];
        
        for (int r = 0; r < rows; r++) {
            grid[r] = lines.get(r).toCharArray();
        }

        boolean[][] visited = new boolean[rows][cols];
        long totalPrice = 0; // Using long to prevent potential overflow on large inputs
        
        // Directions for Up, Down, Left, Right
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!visited[r][c]) {
                    char plantType = grid[r][c];
                    long area = 0;
                    long perimeter = 0;

                    Stack<int[]> stack = new Stack<>();
                    stack.push(new int[]{r, c});
                    visited[r][c] = true;

                    while (!stack.isEmpty()) {
                        int[] current = stack.pop();
                        int currR = current[0];
                        int currC = current[1];
                        area++;

                        // Check 4 neighbors
                        for (int[] dir : directions) {
                            int nr = currR + dir[0];
                            int nc = currC + dir[1];

                            // Within bounds
                            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                                if (grid[nr][nc] == plantType) {
                                    if (!visited[nr][nc]) {
                                        visited[nr][nc] = true;
                                        stack.push(new int[]{nr, nc});
                                    }
                                } else {
                                    // Neighbor is a different plant -> adds 1 to perimeter
                                    perimeter++;
                                }
                            } else {
                                // Out of bounds -> boundary of the map -> adds 1 to perimeter
                                perimeter++;
                            }
                        }
                    }
                    totalPrice += area * perimeter;
                }
            }
        }
        
        System.out.println("Total price of fencing all regions: " + totalPrice);
    }
}