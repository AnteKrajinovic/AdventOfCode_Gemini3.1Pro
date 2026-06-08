import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class part2 {
    public static void main(String[] args) {
        String filename = "input.txt";
        List<String> grid = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                grid.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading " + filename);
            e.printStackTrace();
            return;
        }

        int R = grid.size();
        if (R == 0) return;
        int C = grid.get(0).length();
        int sr = -1, sc = -1;

        // Find Start and End positions
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < C; j++) {
                char ch = grid.get(i).charAt(j);
                if (ch == 'S') {
                    sr = i;
                    sc = j;
                }
            }
        }

        // BFS to find the time taken (distance) from start to all track points
        int[][] dist = new int[R][C];
        for (int[] row : dist) {
            Arrays.fill(row, -1);
        }
        
        dist[sr][sc] = 0;
        Queue<int[]> q = new LinkedList<>();
        q.offer(new int[]{sr, sc});

        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        while (!q.isEmpty()) {
            int[] curr = q.poll();
            int r = curr[0];
            int c = curr[1];

            for (int i = 0; i < 4; i++) {
                int nr = r + dr[i];
                int nc = c + dc[i];

                if (nr >= 0 && nr < R && nc >= 0 && nc < C && grid.get(nr).charAt(nc) != '#' && dist[nr][nc] == -1) {
                    dist[nr][nc] = dist[r][c] + 1;
                    q.offer(new int[]{nr, nc});
                }
            }
        }

        int count = 0;
        int minSaveTarget = 100;
        
        // Loop over every position on the race track
        for (int r = 0; r < R; r++) {
            for (int c = 0; c < C; c++) {
                if (dist[r][c] != -1) {
                    // Explore all valid cheat destinations (Manhattan distance <= 20)
                    for (int dr_cheat = -20; dr_cheat <= 20; dr_cheat++) {
                        for (int dc_cheat = -20; dc_cheat <= 20; dc_cheat++) {
                            int mDist = Math.abs(dr_cheat) + Math.abs(dc_cheat);
                            
                            // A valid cheat spans up to 20 picoseconds
                            if (mDist > 0 && mDist <= 20) {
                                int nr = r + dr_cheat;
                                int nc = c + dc_cheat;
                                
                                // Ensure destination is within bounds and is a normal track
                                if (nr >= 0 && nr < R && nc >= 0 && nc < C && dist[nr][nc] != -1) {
                                    // Calculate time saved: original path distance to dest - original path distance to current - cheat duration
                                    int save = dist[nr][nc] - dist[r][c] - mDist;
                                    if (save >= minSaveTarget) {
                                        count++;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        System.out.println("Number of cheats saving at least 100 picoseconds: " + count);
    }
}