import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class pytojava {

    // Helper records to store coordinates and BFS node states cleanly
    record Point(int x, int y) {}
    record Node(int x, int y, int steps) {}

    public static void main(String[] args) {
        try {
            int minSteps = solve();
            System.out.println("Minimum steps needed to reach the exit: " + minSteps);
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    public static int solve() throws IOException {
        // Read lines from the file
        List<String> lines = Files.readAllLines(Paths.get("input.txt"));
        
        // Parse the first 1024 falling bytes
        Set<Point> corrupted = new HashSet<>();
        for (int i = 0; i < 1024 && i < lines.size(); i++) {
            String[] parts = lines.get(i).trim().split(",");
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            corrupted.add(new Point(x, y));
        }

        // Grid boundaries (0 to 70 inclusive)
        final int GRID_SIZE = 70;
        
        // Setup for BFS
        Queue<Node> queue = new LinkedList<>();
        Set<Point> visited = new HashSet<>();
        
        queue.add(new Node(0, 0, 0));
        visited.add(new Point(0, 0));

        // Directions: Right, Down, Left, Up
        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            // Check if we reached the exit
            if (current.x() == GRID_SIZE && current.y() == GRID_SIZE) {
                return current.steps();
            }

            // Explore neighbors
            for (int[] dir : directions) {
                int nx = current.x() + dir[0];
                int ny = current.y() + dir[1];

                // Check bounds
                if (nx >= 0 && nx <= GRID_SIZE && ny >= 0 && ny <= GRID_SIZE) {
                    Point nextPoint = new Point(nx, ny);
                    
                    // Check if the coordinate is safe and unvisited
                    if (!corrupted.contains(nextPoint) && !visited.contains(nextPoint)) {
                        visited.add(nextPoint);
                        queue.add(new Node(nx, ny, current.steps() + 1));
                    }
                }
            }
        }

        return -1; // No path found
    }
}