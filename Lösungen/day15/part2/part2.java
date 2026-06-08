import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class part2 {
    public static void main(String[] args) throws Exception {
        // Read the input directly from file
        String content = new String(Files.readAllBytes(Paths.get("input.txt")));
        List<String> mapLines = new ArrayList<>();
        StringBuilder moves = new StringBuilder();
        
        boolean parsingMap = true;
        for (String line : content.split("\r?\n")) {
            if (line.isEmpty()) {
                parsingMap = false;
                continue;
            }
            if (parsingMap) {
                mapLines.add(line);
            } else {
                moves.append(line);
            }
        }
        
        // Build the scaled-up warehouse map
        int R = mapLines.size();
        int C = mapLines.get(0).length() * 2;
        char[][] grid = new char[R][C];
        int ry = -1, rx = -1;
        
        for (int i = 0; i < R; i++) {
            String orig = mapLines.get(i);
            for (int j = 0; j < orig.length(); j++) {
                char c = orig.charAt(j);
                if (c == '#') {
                    grid[i][2*j] = '#';
                    grid[i][2*j+1] = '#';
                } else if (c == 'O') {
                    grid[i][2*j] = '[';
                    grid[i][2*j+1] = ']';
                } else if (c == '.') {
                    grid[i][2*j] = '.';
                    grid[i][2*j+1] = '.';
                } else if (c == '@') {
                    grid[i][2*j] = '@';
                    grid[i][2*j+1] = '.';
                    ry = i;
                    rx = 2*j;
                }
            }
        }
        
        // Execute movements
        for (int i = 0; i < moves.length(); i++) {
            char m = moves.charAt(i);
            int dy = 0, dx = 0;
            if (m == '^') dy = -1;
            else if (m == 'v') dy = 1;
            else if (m == '<') dx = -1;
            else if (m == '>') dx = 1;
            else continue;
            
            if (canMove(grid, ry, rx, dy, dx)) {
                doMove(grid, ry, rx, dy, dx);
                ry += dy;
                rx += dx;
            }
        }
        
        // Sum up the GPS coordinates
        long sum = 0;
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < C; j++) {
                if (grid[i][j] == '[') {
                    sum += 100L * i + j;
                }
            }
        }
        System.out.println(sum);
    }
    
    // Checks if the entity at (x, y) can be pushed along vector (dx, dy)
    static boolean canMove(char[][] grid, int y, int x, int dy, int dx) {
        char c = grid[y][x];
        if (c == '.') return true;
        if (c == '#') return false;
        
        if (c == '[' || c == ']') {
            if (dx != 0) {
                // Horizontal push is linear
                return canMove(grid, y, x + dx, dy, dx);
            } else {
                // Vertical push tests both parts of the box recursively
                if (c == '[') {
                    return canMove(grid, y + dy, x, dy, dx) && canMove(grid, y + dy, x + 1, dy, dx);
                } else {
                    return canMove(grid, y + dy, x - 1, dy, dx) && canMove(grid, y + dy, x, dy, dx);
                }
            }
        }
        if (c == '@') {
            return canMove(grid, y + dy, x + dx, dy, dx);
        }
        return false;
    }
    
    // Executes the move, mutating the grid cells
    static void doMove(char[][] grid, int y, int x, int dy, int dx) {
        char c = grid[y][x];
        if (c == '.') return; // Safety return, duplicate nested calls may target empty dots
        
        if (c == '[' || c == ']') {
            if (dx != 0) {
                // Horizontal shift
                doMove(grid, y, x + dx, dy, dx);
                grid[y][x + dx] = grid[y][x];
                grid[y][x] = '.';
            } else {
                // Vertical shift needs to move both parts
                if (c == '[') {
                    doMove(grid, y + dy, x, dy, dx);
                    doMove(grid, y + dy, x + 1, dy, dx);
                    grid[y + dy][x] = '[';
                    grid[y + dy][x + 1] = ']';
                    grid[y][x] = '.';
                    grid[y][x + 1] = '.';
                } else {
                    doMove(grid, y + dy, x - 1, dy, dx);
                    doMove(grid, y + dy, x, dy, dx);
                    grid[y + dy][x - 1] = '[';
                    grid[y + dy][x] = ']';
                    grid[y][x - 1] = '.';
                    grid[y][x] = '.';
                }
            }
        } else if (c == '@') {
            // Move the robot
            doMove(grid, y + dy, x + dx, dy, dx);
            grid[y + dy][x + dx] = '@';
            grid[y][x] = '.';
        }
    }
}