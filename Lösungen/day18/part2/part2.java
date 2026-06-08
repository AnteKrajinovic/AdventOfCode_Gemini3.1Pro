import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class part2 {

    static class Point {
        int x, y;
        
        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) {
        int gridSize = 71; // 0 to 70 inclusive
        
        try {
            // Replace with the actual path to your input file if necessary
            List<String> lines = Files.readAllLines(Paths.get("f:/uni/bachelor projekt/day18/part2/input.txt"));
            
            // Binary search to find the first byte that cuts off the path
            int low = 0;
            int high = lines.size() - 1;
            int firstBlockingIndex = -1;
            
            while (low <= high) {
                int mid = low + (high - low) / 2;
                
                // Check if we can reach the exit after 'mid + 1' bytes have fallen
                if (canReachExit(lines, mid + 1, gridSize)) {
                    // Path still exists, we need to drop more bytes
                    low = mid + 1;
                } else {
                    // Path is blocked, the blocking byte might be this one or earlier
                    firstBlockingIndex = mid;
                    high = mid - 1;
                }
            }
            
            if (firstBlockingIndex != -1) {
                System.out.println(lines.get(firstBlockingIndex));
            } else {
                System.out.println("Path is never completely blocked.");
            }
            
        } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
        }
    }
    
    private static boolean canReachExit(List<String> lines, int bytesToSimulate, int gridSize) {
        boolean[][] corrupted = new boolean[gridSize][gridSize];
        
        // Simulate the falling bytes for the current check
        for (int i = 0; i < bytesToSimulate; i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            
            String[] parts = line.split(",");
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            corrupted[y][x] = true;
        }
        
        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};
        
        boolean[][] visited = new boolean[gridSize][gridSize];
        Queue<Point> queue = new LinkedList<>();
        
        queue.add(new Point(0, 0));
        visited[0][0] = true;
        
        while (!queue.isEmpty()) {
            Point current = queue.poll();
            
            if (current.x == gridSize - 1 && current.y == gridSize - 1) {
                return true; // Path found
            }
            
            for (int i = 0; i < 4; i++) {
                int nx = current.x + dx[i];
                int ny = current.y + dy[i];
                
                if (nx >= 0 && nx < gridSize && ny >= 0 && ny < gridSize && 
                    !corrupted[ny][nx] && !visited[ny][nx]) {
                    
                    visited[ny][nx] = true;
                    queue.add(new Point(nx, ny));
                }
            }
        }
        
        return false; // Path perfectly blocked
    }
}