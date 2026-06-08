import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class pytojava {

    // A simple record to hold grid coordinates (available in Java 14+)
    record Point(int r, int c) {}

    public static void main(String[] args) {
        // Change this path if input.txt is located somewhere else relative to your execution folder
        String inputFile = "input.txt";
        List<int[]> gridList = new ArrayList<>();

        // 1. Read the input file and create the 2D grid
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                int[] row = new int[line.length()];
                for (int i = 0; i < line.length(); i++) {
                    row[i] = line.charAt(i) - '0'; // Convert char to int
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

        int rows = gridList.size();
        int cols = gridList.get(0).length;
        int[][] grid = gridList.toArray(new int[0][0]);

        // 2. Find all trailheads (points with height 0)
        List<Point> trailheads = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 0) {
                    trailheads.add(new Point(r, c));
                }
            }
        }

        int totalScore = 0;
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // Up, Down, Left, Right

        // 3. Perform a BFS from each trailhead
        for (Point start : trailheads) {
            Set<Point> visited = new HashSet<>();
            visited.add(start);
            
            Queue<Point> queue = new LinkedList<>();
            queue.add(start);
            
            Set<Point> reachableNines = new HashSet<>();

            while (!queue.isEmpty()) {
                Point current = queue.poll();
                int r = current.r;
                int c = current.c;
                int currentHeight = grid[r][c];

                // If we reached a 9, add it to our unique set of destinations for this trailhead
                if (currentHeight == 9) {
                    reachableNines.add(current);
                    continue;
                }

                // Check all 4 neighbors
                for (int[] dir : directions) {
                    int nr = r + dir[0];
                    int nc = c + dir[1];
                    
                    // Ensure neighbor is within grid bounds
                    if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                        // The slope must increase by exactly 1
                        if (grid[nr][nc] == currentHeight + 1) {
                            Point neighbor = new Point(nr, nc);
                            if (!visited.contains(neighbor)) {
                                visited.add(neighbor);
                                queue.add(neighbor);
                            }
                        }
                    }
                }
            }
            
            // Add the number of unique 9s reached from this starting position
            totalScore += reachableNines.size();
        }

        // 4. Print the final result
        System.out.println("Total score of all trailheads: " + totalScore);
    }
}