import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class pytojava {

    // Helper record to easily store coordinates
    record Point(int x, int y) {}

    public static void main(String[] args) {
        try {
            String result = solve();
            System.out.println("Coordinates of the first blocking byte: " + result);
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    private static boolean hasPath(Set<Point> corrupted) {
        final int GRID_SIZE = 70;
        Queue<Point> queue = new LinkedList<>();
        Set<Point> visited = new HashSet<>();

        Point start = new Point(0, 0);
        queue.add(start);
        visited.add(start);

        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        while (!queue.isEmpty()) {
            Point current = queue.poll();

            // Reached the exit
            if (current.x() == GRID_SIZE && current.y() == GRID_SIZE) {
                return true;
            }

            // Explore neighbors
            for (int[] dir : directions) {
                int nx = current.x() + dir[0];
                int ny = current.y() + dir[1];

                // Check bounds and if coordinate is safe and unvisited
                if (nx >= 0 && nx <= GRID_SIZE && ny >= 0 && ny <= GRID_SIZE) {
                    Point nextPoint = new Point(nx, ny);
                    if (!corrupted.contains(nextPoint) && !visited.contains(nextPoint)) {
                        visited.add(nextPoint);
                        queue.add(nextPoint);
                    }
                }
            }
        }
        
        return false; // No path available
    }

    public static String solve() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get("input.txt"));
        List<Point> bytesList = new ArrayList<>();

        // Parse all the bytes
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            String[] parts = line.split(",");
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            bytesList.add(new Point(x, y));
        }

        // Binary search setup: we already know minimum bound is 1024 from Part 1
        int low = 1024;
        int high = bytesList.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Generate the corrupted set for the first 'mid' bytes
            Set<Point> corrupted = new HashSet<>(bytesList.subList(0, mid));

            if (hasPath(corrupted)) {
                low = mid + 1; // Path still exists, try adding more bytes
            } else {
                high = mid - 1; // Path is blocked, try with fewer bytes
            }
        }

        // 'high' holds the max number of elements that keeps the path open.
        // The element blocking the path is the exact next one (at index 'high').
        Point blockingByte = bytesList.get(high);
        return blockingByte.x() + "," + blockingByte.y();
    }
}