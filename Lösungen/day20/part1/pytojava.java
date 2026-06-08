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
            // Read all lines from input.txt
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            if (lines.isEmpty()) return;

            int R = lines.size();
            int C = lines.get(0).length();
            char[][] grid = new char[R][C];
            
            Point start = null;
            
            // Parse grid and locate the Start ('S') position
            for (int r = 0; r < R; r++) {
                String line = lines.get(r);
                for (int c = 0; c < C; c++) {
                    grid[r][c] = line.charAt(c);
                    if (grid[r][c] == 'S') {
                        start = new Point(r, c);
                    } 
                    // We don't strictly need to store 'E' since we map the entire track
                }
            }

            // A 2D array to store distances, initialized to -1
            int[][] distances = new int[R][C];
            for (int r = 0; r < R; r++) {
                for (int c = 0; c < C; c++) {
                    distances[r][c] = -1;
                }
            }

            // BFS Initialization
            Queue<Point> queue = new ArrayDeque<>();
            queue.add(start);
            distances[start.r()][start.c()] = 0;

            // 4 directional movements
            int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

            // Walk the track and record the distance to every reachable point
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

            // Possible relative coordinates for a manhattan distance of exactly 2
            int[][] cheatOffsets = {
                {-2, 0}, {2, 0}, {0, -2}, {0, 2}, // 2 steps in a straight line
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1} // 1 step in each axis (diagonal)
            };

            int count = 0;

            // Iterate over every node on our tracked path
            for (int r = 0; r < R; r++) {
                for (int c = 0; c < C; c++) {
                    if (distances[r][c] != -1) {
                        int distStart = distances[r][c];
                        
                        // Check all possible cheat destinations 2 units away
                        for (int[] offset : cheatOffsets) {
                            int nr = r + offset[0];
                            int nc = c + offset[1];

                            // Ensure destination is in bounds and is also a valid track space
                            if (nr >= 0 && nr < R && nc >= 0 && nc < C && distances[nr][nc] != -1) {
                                int distEnd = distances[nr][nc];
                                // The cheat takes exactly 2 picoseconds
                                int saved = distEnd - distStart - 2;
                                
                                // We are looking for cheats that save at least 100 picoseconds
                                if (saved >= 100) {
                                    count++;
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