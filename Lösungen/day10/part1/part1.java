import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class part1 {

    public static void main(String[] args) {
        List<String> mapLines = new ArrayList<>();
        try {
            // Adjust the file path if required, assuming input.txt is in the same directory day10
            File file = new File("f:\\uni\\bachelor projekt\\day10\\input.txt");
            if (!file.exists()) {
                file = new File("input.txt");
            }
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    mapLines.add(line);
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred trying to read the file.");
            e.printStackTrace();
            return;
        }

        int rows = mapLines.size();
        if (rows == 0) return;
        int cols = mapLines.get(0).length();
        int[][] map = new int[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = mapLines.get(r).charAt(c);
                if (ch >= '0' && ch <= '9') {
                    map[r][c] = ch - '0';
                } else {
                    map[r][c] = -1; // Impassable
                }
            }
        }

        int totalScore = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (map[r][c] == 0) {
                    totalScore += calculateTrailheadScore(map, r, c, rows, cols);
                }
            }
        }

        System.out.println("The sum of the scores of all trailheads is: " + totalScore);
    }

    private static int calculateTrailheadScore(int[][] map, int startRow, int startCol, int rows, int cols) {
        Set<String> reachableNines = new HashSet<>();
        boolean[][] visited = new boolean[rows][cols];
        dfs(map, startRow, startCol, rows, cols, 0, reachableNines, visited);
        return reachableNines.size();
    }

    private static void dfs(int[][] map, int r, int c, int rows, int cols, int currentHeight, Set<String> reachableNines, boolean[][] visited) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) return;
        if (map[r][c] != currentHeight) return;

        if (currentHeight == 9) {
            reachableNines.add(r + "," + c);
            return;
        }
        
        visited[r][c] = true;

        // Try all 4 directions
        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        for (int i = 0; i < 4; i++) {
            int nr = r + dr[i];
            int nc = c + dc[i];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !visited[nr][nc]) {
                dfs(map, nr, nc, rows, cols, currentHeight + 1, reachableNines, visited);
            }
        }
        
        visited[r][c] = false; // backtrack
    }
}