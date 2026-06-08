import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class part2 {

    public static void main(String[] args) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            if (lines.isEmpty()) {
                System.out.println("Input is empty.");
                return;
            }
            int rows = lines.size();
            int cols = lines.get(0).length();
            
            char[][] grid = new char[rows][cols];
            int startR = -1, startC = -1, startDir = -1;
            
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    grid[r][c] = lines.get(r).charAt(c);
                    if (grid[r][c] == '^') { startR = r; startC = c; startDir = 0; }
                    else if (grid[r][c] == '>') { startR = r; startC = c; startDir = 1; }
                    else if (grid[r][c] == 'v') { startR = r; startC = c; startDir = 2; }
                    else if (grid[r][c] == '<') { startR = r; startC = c; startDir = 3; }
                }
            }
            
            if (startR == -1) {
                System.out.println("Guard not found.");
                return;
            }

            int[] dr = {-1, 0, 1, 0};
            int[] dc = {0, 1, 0, -1};
            
            // 1. Get initial path to identify candidate obstacle positions
            Set<String> initialPath = getInitialPath(grid, startR, startC, startDir, rows, cols, dr, dc);
            
            // Remove the starting position since we can't place an obstacle there
            initialPath.remove(startR + "," + startC);
            
            int loopCount = 0;
            
            // 2. Test each candidate position
            for (String pos : initialPath) {
                String[] parts = pos.split(",");
                int rCand = Integer.parseInt(parts[0]);
                int cCand = Integer.parseInt(parts[1]);
                
                // Place temporary obstacle
                grid[rCand][cCand] = '#';
                
                if (causesLoop(grid, startR, startC, startDir, rows, cols, dr, dc)) {
                    loopCount++;
                }
                
                // Remove temporary obstacle
                grid[rCand][cCand] = '.';
            }
            
            System.out.println("Possible positions for new obstruction: " + loopCount);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Set<String> getInitialPath(char[][] grid, int r, int c, int dir, int rows, int cols, int[] dr, int[] dc) {
        Set<String> visited = new HashSet<>();
        visited.add(r + "," + c);
        
        while (true) {
            int nr = r + dr[dir];
            int nc = c + dc[dir];
            
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                break;
            }
            
            if (grid[nr][nc] == '#') {
                dir = (dir + 1) % 4;
            } else {
                r = nr;
                c = nc;
                visited.add(r + "," + c);
            }
        }
        return visited;
    }

    private static boolean causesLoop(char[][] grid, int r, int c, int dir, int rows, int cols, int[] dr, int[] dc) {
        // [row][col][direction]
        boolean[][][] visitedStates = new boolean[rows][cols][4];
        
        while (true) {
            if (visitedStates[r][c][dir]) {
                return true; // We've been exactly here facing exactly this way -> Loop!
            }
            
            visitedStates[r][c][dir] = true;
            
            int nr = r + dr[dir];
            int nc = c + dc[dir];
            
            // Left the map
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                return false; 
            }
            
            if (grid[nr][nc] == '#') {
                dir = (dir + 1) % 4;
            } else {
                r = nr;
                c = nc;
            }
        }
    }
}