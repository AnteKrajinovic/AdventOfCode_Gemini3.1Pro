import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class pytojava {

    // Java 16+ records for clean and efficient data holding
    record Point(int r, int c) {}
    record State(int r, int c, int dir) {}

    public static void main(String[] args) {
        solve("input.txt");
    }

    public static void solve(String inputFile) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(inputFile));
            if (lines.isEmpty()) return;

            int rows = lines.size();
            int cols = lines.get(0).length();
            char[][] grid = new char[rows][cols];

            int startR = -1;
            int startC = -1;
            int startDir = 0;

            // 0 = up, 1 = right, 2 = down, 3 = left
            int[][] directions = { {-1, 0}, {0, 1}, {1, 0}, {0, -1} };

            for (int i = 0; i < rows; i++) {
                grid[i] = lines.get(i).toCharArray();
                for (int j = 0; j < cols; j++) {
                    if (grid[i][j] == '^' || grid[i][j] == '>' || grid[i][j] == 'v' || grid[i][j] == '<') {
                        startR = i;
                        startC = j;
                        if (grid[i][j] == '^') startDir = 0;
                        else if (grid[i][j] == '>') startDir = 1;
                        else if (grid[i][j] == 'v') startDir = 2;
                        else if (grid[i][j] == '<') startDir = 3;
                        
                        grid[i][j] = '.'; // Remove the guard from the grid
                    }
                }
            }

            if (startR == -1) {
                System.out.println("Guard not found on the map!");
                return;
            }

            // First, find the normal path visited spaces
            Set<Point> normalVisited = new HashSet<>();
            int r = startR, c = startC, dirIdx = startDir;

            while (true) {
                normalVisited.add(new Point(r, c));
                int nr = r + directions[dirIdx][0];
                int nc = c + directions[dirIdx][1];

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                    break;
                }

                if (grid[nr][nc] == '#') {
                    dirIdx = (dirIdx + 1) % 4;
                } else {
                    r = nr;
                    c = nc;
                }
            }

            // We can't place a block at the starting position
            normalVisited.remove(new Point(startR, startC));

            int loopPositionsCount = 0;

            // Check every visited position as a candidate for a new obstacle
            for (Point obs : normalVisited) {
                int obsR = obs.r();
                int obsC = obs.c();
                
                int currR = startR;
                int currC = startC;
                int currDir = startDir;

                Set<State> visitedStates = new HashSet<>();

                while (true) {
                    State state = new State(currR, currC, currDir);
                    
                    // If we've seen this exact state before, it's an infinite loop
                    if (!visitedStates.add(state)) {
                        loopPositionsCount++;
                        break;
                    }

                    int nr = currR + directions[currDir][0];
                    int nc = currC + directions[currDir][1];

                    // Left the map, no loop
                    if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                        break;
                    }

                    // Treat the candidate coordinate as a wall
                    if (grid[nr][nc] == '#' || (nr == obsR && nc == obsC)) {
                        currDir = (currDir + 1) % 4;
                    } else {
                        currR = nr;
                        currC = nc;
                    }
                }
            }

            System.out.println("Options to create a loop: " + loopPositionsCount);

        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }
}