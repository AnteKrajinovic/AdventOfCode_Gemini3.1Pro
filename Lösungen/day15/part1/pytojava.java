import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class pytojava {
    public static void main(String[] args) {
        try {
            // Read all lines from the file
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            
            List<String> gridLines = new ArrayList<>();
            StringBuilder movesBuilder = new StringBuilder();
            boolean parsingMoves = false;
            
            // Separate the grid from the moves based on the blank line
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    parsingMoves = true;
                    continue;
                }
                
                if (parsingMoves) {
                    movesBuilder.append(line.trim());
                } else {
                    gridLines.add(line);
                }
            }
            
            // Build the 2D char array for the grid
            char[][] grid = new char[gridLines.size()][];
            for (int i = 0; i < gridLines.size(); i++) {
                grid[i] = gridLines.get(i).toCharArray();
            }
            
            String moves = movesBuilder.toString();

            // Find the starting position of the robot
            int rx = 0, ry = 0;
            boolean found = false;
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid[y].length; x++) {
                    if (grid[y][x] == '@') {
                        rx = x;
                        ry = y;
                        found = true;
                        break;
                    }
                }
                if (found) break;
            }

            // Process each move
            for (char m : moves.toCharArray()) {
                int dx = 0, dy = 0;
                
                // Define directional vectors based on the character
                if (m == '^') dy = -1;
                else if (m == 'v') dy = 1;
                else if (m == '<') dx = -1;
                else if (m == '>') dx = 1;
                else continue; // Ignore invalid characters

                int nx = rx + dx;
                int ny = ry + dy;

                if (grid[ny][nx] == '#') {
                    // Wall in front, nothing moves
                    continue;
                } else if (grid[ny][nx] == '.') {
                    // Empty space, robot moves
                    grid[ry][rx] = '.';
                    rx = nx;
                    ry = ny;
                    grid[ry][rx] = '@';
                } else if (grid[ny][nx] == 'O') {
                    // Box in front, find the end of the line of boxes
                    int cx = nx;
                    int cy = ny;
                    while (grid[cy][cx] == 'O') {
                        cx += dx;
                        cy += dy;
                    }

                    if (grid[cy][cx] == '#') {
                        // Line of boxes blocked by a wall, nothing moves
                        continue;
                    } else if (grid[cy][cx] == '.') {
                        // Empty space after boxes, everything shifts
                        grid[cy][cx] = 'O';      // The last box moves to the empty space
                        grid[ny][nx] = '@';      // The robot moves to the first box's space
                        grid[ry][rx] = '.';      // The robot's old space becomes empty
                        rx = nx;
                        ry = ny;
                    }
                }
            }

            // Compute GPS coordinates
            long ans = 0;
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid[y].length; x++) {
                    if (grid[y][x] == 'O') {
                        ans += 100L * y + x;
                    }
                }
            }

            System.out.println(ans);

        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }
}