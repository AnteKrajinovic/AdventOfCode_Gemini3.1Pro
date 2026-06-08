import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class PyToJava {
    // A simple record to hold grid coordinates
    record Point(int r, int c) {}

    public static void main(String[] args) {
        try {
            // Read the map from input.txt
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            if (lines.isEmpty()) return;

            int R = lines.size();
            int C = lines.get(0).length();
            char[][] grid = new char[R][C];
            
            Point start = null;
            
            for (int r = 0; r < R; r++) {
                String line = lines.get(r);
                for (int c = 0; c < C; c++) {
                    grid[r][c] = line.charAt(c);
                    if (grid[r][c] == 'S') {
                        start = new Point(r, c);
                    }
                }
            }

            // Initialize distances to -1
            int[][] distances = new int[R][C];
            for (int r = 0; r < R; r++) {
                for (int c = 0; c < C; c++) {
                    distances[r][c] = -1;
                }
            }

            // Perform Breadth-First Search to map the track distances
            Queue<Point> queue = new ArrayDeque<>();
            queue.add(start);
            distances[start.r()][start.c()] = 0;

            int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

            while (!queue.isEmpty()) {
                Point curr = queue.poll();
                int r = curr.r();
                int c = curr.c();
                int d = distances[r][c];

                for (int[] dir : dirs) {
                    int nr = r + dir[0];
                    int nc = c + dir[1];

                    if (nr >= 0 && nr < R && nc >= 0 && nc < C && grid[nr][nc] != '#') {
                        if (distances[nr][nc] == -1) {
                            distances[nr][nc] = d + 1;
                            queue.add(new Point(nr, nc));
                        }
                    }
                }
            }

            int count = 0;
            int maxCheatTime = 20;

            // Iterate over all squares that are part of the valid track
            for (int r = 0; r < R; r++) {
                for (int c = 0; c < C; c++) {
                    if (distances[r][c] != -1) {
                        int distStart = distances[r][c];
                        
                        // Look at all possible endpoints within a Manhattan distance of 20
                        for (int dr = -maxCheatTime; dr <= maxCheatTime; dr++) {
                            for (int dc = -maxCheatTime; dc <= maxCheatTime; dc++) {
                                int manhattan = Math.abs(dr) + Math.abs(dc);
                                
                                // We only care about cheats taking between 2 and 20 jumps inclusive
                                if (manhattan >= 2 && manhattan <= maxCheatTime) {
                                    int nr = r + dr;
                                    int nc = c + dc;
                                    
                                    // Make sure the destination is inside the grid and is on the track
                                    if (nr >= 0 && nr < R && nc >= 0 && nc < C && distances[nr][nc] != -1) {
                                        int distEnd = distances[nr][nc];
                                        
                                        // Calculate the time saved
                                        int saved = distEnd - distStart - manhattan;
                                        
                                        if (saved >= 100) {
                                            count++;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            System.out.println("Cheats saving at least 100 picoseconds: " + count);

        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }
}