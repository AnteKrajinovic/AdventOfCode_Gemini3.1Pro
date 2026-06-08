import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class pytojava {

    public static void main(String[] args) {
        try {
            Path inputPath = Paths.get("input.txt");
            List<String> lines = Files.readAllLines(inputPath);
            lines.removeIf(String::isBlank);

            if (lines.isEmpty()) {
                System.out.println("Input file is empty.");
                return;
            }

            int R = lines.size();
            int C = lines.get(0).length();
            char[][] grid = new char[R][C];
            for (int r = 0; r < R; r++) {
                grid[r] = lines.get(r).toCharArray();
            }

            boolean[][] visited = new boolean[R][C];
            long totalPrice = 0;

            int[] dr = {-1, 1, 0, 0};
            int[] dc = {0, 0, -1, 1};

            for (int r = 0; r < R; r++) {
                for (int c = 0; c < C; c++) {
                    if (!visited[r][c]) {
                        char plantType = grid[r][c];
                        Set<String> region = new HashSet<>();

                        Queue<int[]> q = new LinkedList<>();
                        q.add(new int[]{r, c});
                        visited[r][c] = true;
                        region.add(r + "," + c);

                        int minR = r, maxR = r, minC = c, maxC = c;

                        while (!q.isEmpty()) {
                            int[] curr = q.poll();
                            int currR = curr[0];
                            int currC = curr[1];

                            minR = Math.min(minR, currR);
                            maxR = Math.max(maxR, currR);
                            minC = Math.min(minC, currC);
                            maxC = Math.max(maxC, currC);

                            for (int i = 0; i < 4; i++) {
                                int nr = currR + dr[i];
                                int nc = currC + dc[i];

                                if (nr >= 0 && nr < R && nc >= 0 && nc < C && !visited[nr][nc] && grid[nr][nc] == plantType) {
                                    visited[nr][nc] = true;
                                    region.add(nr + "," + nc);
                                    q.add(new int[]{nr, nc});
                                }
                            }
                        }

                        long area = region.size();
                        long corners = 0;

                        // Check all 2x2 grid intersections surrounding the cells in the region
                        for (int ir = minR; ir <= maxR + 1; ir++) {
                            for (int ic = minC; ic <= maxC + 1; ic++) {
                                
                                boolean topLeft = region.contains((ir - 1) + "," + (ic - 1));
                                boolean topRight = region.contains((ir - 1) + "," + ic);
                                boolean bottomLeft = region.contains(ir + "," + (ic - 1));
                                boolean bottomRight = region.contains(ir + "," + ic);

                                int count = 0;
                                if (topLeft) count++;
                                if (topRight) count++;
                                if (bottomLeft) count++;
                                if (bottomRight) count++;

                                if (count == 1 || count == 3) {
                                    corners++;
                                } else if (count == 2) {
                                    if ((topLeft && bottomRight) || (topRight && bottomLeft)) {
                                        corners += 2;
                                    }
                                }
                            }
                        }

                        totalPrice += area * corners;
                    }
                }
            }

            System.out.println("Total price of fencing all regions (bulk discount): " + totalPrice);

        } catch (IOException e) {
            System.out.println("Error reading input.txt: " + e.getMessage());
        }
    }
}