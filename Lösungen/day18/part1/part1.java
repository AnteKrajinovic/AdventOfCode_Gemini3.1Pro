import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class part1 {

    static class Point {
        int x, y, steps;
        
        Point(int x, int y, int steps) {
            this.x = x;
            this.y = y;
            this.steps = steps;
        }
    }

    public static void main(String[] args) {
        int gridSize = 71; // 0 to 70 inclusive
        boolean[][] corrupted = new boolean[gridSize][gridSize];
        
        try {
            // Replace with the actual path to your input file
            List<String> lines = Files.readAllLines(Paths.get("f:/uni/bachelor projekt/day18/part1/input.txt"));
            
            // Simulate the first 1024 bytes falling
            int bytesToSimulate = Math.min(1024, lines.size());
            for (int i = 0; i < bytesToSimulate; i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                
                String[] parts = line.split(",");
                int x = Integer.parseInt(parts[0]);
                int y = Integer.parseInt(parts[1]);
                
                corrupted[y][x] = true;
            }
            
            // BFS to find the shortest path
            int minSteps = findShortestPath(corrupted, gridSize);
            if (minSteps != -1) {
                System.out.println("Minimum number of steps: " + minSteps);
            } else {
                System.out.println("No path found to the exit.");
            }
            
        } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
        }
    }
    
    private static int findShortestPath(boolean[][] corrupted, int gridSize) {
        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};
        
        boolean[][] visited = new boolean[gridSize][gridSize];
        Queue<Point> queue = new LinkedList<>();
        
        // Start at top-left corner
        queue.add(new Point(0, 0, 0));
        visited[0][0] = true;
        
        while (!queue.isEmpty()) {
            Point current = queue.poll();
            
            // Reached the exit at bottom-right corner
            if (current.x == gridSize - 1 && current.y == gridSize - 1) {
                return current.steps;
            }
            
            // Explore neighbors
            for (int i = 0; i < 4; i++) {
                int nx = current.x + dx[i];
                int ny = current.y + dy[i];
                
                // Check boundaries, corruption, and if already visited
                if (nx >= 0 && nx < gridSize && ny >= 0 && ny < gridSize && 
                    !corrupted[ny][nx] && !visited[ny][nx]) {
                    
                    visited[ny][nx] = true;
                    queue.add(new Point(nx, ny, current.steps + 1));
                }
            }
        }
        
        return -1; // No path found
    }
}