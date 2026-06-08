import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class part1 {

    static class Point {
        int r, c;

        Point(int r, int c) {
            this.r = r;
            this.c = c;
        }
    }

    public static void main(String[] args) {
        try {
            // Read input file
            List<String> lines = Files.readAllLines(Path.of("f:/uni/bachelor projekt/day12/part1/input.txt"));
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
                        int area = 0;
                        int perimeter = 0;

                        Queue<Point> queue = new ArrayDeque<>();
                        queue.add(new Point(r, c));
                        visited[r][c] = true;

                        while (!queue.isEmpty()) {
                            Point curr = queue.poll();
                            area++;

                            for (int i = 0; i < 4; i++) {
                                int nr = curr.r + dr[i];
                                int nc = curr.c + dc[i];

                                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                                    if (grid[nr][nc] == plantType) {
                                        if (!visited[nr][nc]) {
                                            visited[nr][nc] = true;
                                            queue.add(new Point(nr, nc));
                                        }
                                    } else {
                                        // Neighbor is a different plant type => forms a perimeter edge
                                        perimeter++;
                                    }
                                } else {
                                    // Out of bounds => forms a perimeter edge
                                    perimeter++;
                                }
                            }
                        }

                        totalPrice += (long) area * perimeter;
                    }
                }
            }

            System.out.println("Total Price: " + totalPrice);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}