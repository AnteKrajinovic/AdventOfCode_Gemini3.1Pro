import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class part2 {

    static class Point {
        int r, c;

        Point(int r, int c) {
            this.r = r;
            this.c = c;
        }
    }

    private static boolean isSame(char[][] grid, int r, int c, char type) {
        if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length) {
            return false;
        }
        return grid[r][c] == type;
    }

    public static void main(String[] args) {
        try {
            // Read input file for part 2
            List<String> lines = Files.readAllLines(Path.of("f:/uni/bachelor projekt/day12/part2/input.txt"));
            if (lines.isEmpty()) return;

            int rows = lines.size();
            int cols = lines.get(0).length();
            char[][] grid = new char[rows][cols];
            for (int i = 0; i < rows; i++) {
                grid[i] = lines.get(i).toCharArray();
            }

            boolean[][] visited = new boolean[rows][cols];
            long totalPrice = 0;

            int[] dr = {-1, 1, 0, 0};
            int[] dc = {0, 0, -1, 1};

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (!visited[r][c]) {
                        char plantType = grid[r][c];
                        long area = 0;
                        long corners = 0; // Number of corners == Number of sides

                        Queue<Point> queue = new ArrayDeque<>();
                        queue.add(new Point(r, c));
                        visited[r][c] = true;

                        while (!queue.isEmpty()) {
                            Point curr = queue.poll();
                            area++;
                            int cr = curr.r;
                            int cc = curr.c;

                            // Check neighbors for corner detection
                            boolean t = isSame(grid, cr - 1, cc, plantType);     // Top
                            boolean b = isSame(grid, cr + 1, cc, plantType);     // Bottom
                            boolean l = isSame(grid, cr, cc - 1, plantType);     // Left
                            boolean r_ = isSame(grid, cr, cc + 1, plantType);    // Right
                            
                            boolean tl = isSame(grid, cr - 1, cc - 1, plantType);// Top-Left
                            boolean tr = isSame(grid, cr - 1, cc + 1, plantType);// Top-Right
                            boolean bl = isSame(grid, cr + 1, cc - 1, plantType);// Bottom-Left
                            boolean br = isSame(grid, cr + 1, cc + 1, plantType);// Bottom-Right

                            // Convex corners
                            if (!t && !l) corners++;
                            if (!t && !r_) corners++;
                            if (!b && !l) corners++;
                            if (!b && !r_) corners++;

                            // Concave corners
                            if (t && l && !tl) corners++;
                            if (t && r_ && !tr) corners++;
                            if (b && l && !bl) corners++;
                            if (b && r_ && !br) corners++;

                            // Add neighbors to BFS queue
                            for (int i = 0; i < 4; i++) {
                                int nr = cr + dr[i];
                                int nc = cc + dc[i];

                                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                                    if (grid[nr][nc] == plantType && !visited[nr][nc]) {
                                        visited[nr][nc] = true;
                                        queue.add(new Point(nr, nc));
                                    }
                                }
                            }
                        }

                        // The number of straight sections of fence is identical to the number of corners
                        totalPrice += area * corners;
                    }
                }
            }

            System.out.println("Total Price (with Bulk Discount): " + totalPrice);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}