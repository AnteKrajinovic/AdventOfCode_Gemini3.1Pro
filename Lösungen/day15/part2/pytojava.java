import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class pytojava {

    // Helper class to store coordinates
    static class Point {
        int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Point point = (Point) o;
            return x == point.x && y == point.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    public static void main(String[] args) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            
            List<String> gridLines = new ArrayList<>();
            StringBuilder movesBuilder = new StringBuilder();
            boolean parsingMoves = false;
            
            // Separate grid from moves and apply the Part 2 transformations
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    parsingMoves = true;
                    continue;
                }
                
                if (parsingMoves) {
                    movesBuilder.append(line.trim());
                } else {
                    String scaledLine = line.replace("#", "##")
                                            .replace("O", "[]")
                                            .replace(".", "..")
                                            .replace("@", "@.");
                    gridLines.add(scaledLine);
                }
            }
            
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
                if (m == '^') dy = -1;
                else if (m == 'v') dy = 1;
                else if (m == '<') dx = -1;
                else if (m == '>') dx = 1;
                else continue; 

                // Horizontal movement (easier, similar to part 1 but dragging characters backwards)
                if (dy == 0) {
                    int nx = rx + dx;
                    int ny = ry + dy;
                    
                    if (grid[ny][nx] == '#') {
                        continue;
                    } else if (grid[ny][nx] == '.') {
                        grid[ry][rx] = '.';
                        rx = nx;
                        ry = ny;
                        grid[ry][rx] = '@';
                    } else if (grid[ny][nx] == '[' || grid[ny][nx] == ']') {
                        int cx = nx;
                        int cy = ny;
                        while (grid[cy][cx] == '[' || grid[cy][cx] == ']') {
                            cx += dx;
                            cy += dy;
                        }
                        
                        if (grid[cy][cx] == '#') {
                            continue;
                        } else if (grid[cy][cx] == '.') {
                            int curr_x = cx;
                            while (curr_x != nx) {
                                grid[cy][curr_x] = grid[cy][curr_x - dx];
                                curr_x -= dx;
                            }
                            grid[ny][nx] = '@';
                            grid[ry][rx] = '.';
                            rx = nx;
                            ry = ny;
                        }
                    }
                } 
                // Vertical movement (requires cascade detection)
                else {
                    int nx = rx + dx;
                    int ny = ry + dy;
                    
                    if (grid[ny][nx] == '#') {
                        continue;
                    } else if (grid[ny][nx] == '.') {
                        grid[ry][rx] = '.';
                        rx = nx;
                        ry = ny;
                        grid[ry][rx] = '@';
                    } else if (grid[ny][nx] == '[' || grid[ny][nx] == ']') {
                        Set<Point> seen = new HashSet<>();
                        List<Point> toCheck = new ArrayList<>();
                        
                        toCheck.add(new Point(rx, ry));
                        boolean isBlocked = false;
                        
                        int i = 0;
                        while (i < toCheck.size()) {
                            Point curr = toCheck.get(i);
                            i++;
                            
                            int checkX = curr.x + dx;
                            int checkY = curr.y + dy;
                            
                            if (grid[checkY][checkX] == '#') {
                                isBlocked = true;
                                break;
                            }
                            
                            if (grid[checkY][checkX] == '[') {
                                Point p1 = new Point(checkX, checkY);
                                if (seen.add(p1)) {
                                    toCheck.add(p1);
                                }
                                Point p2 = new Point(checkX + 1, checkY);
                                if (seen.add(p2)) {
                                    toCheck.add(p2);
                                }
                            } else if (grid[checkY][checkX] == ']') {
                                Point p1 = new Point(checkX, checkY);
                                if (seen.add(p1)) {
                                    toCheck.add(p1);
                                }
                                Point p2 = new Point(checkX - 1, checkY);
                                if (seen.add(p2)) {
                                    toCheck.add(p2);
                                }
                            }
                        }
                        
                        if (isBlocked) {
                            continue;
                        } else {
                            // Reverse iterate through the cascade queue to shift
                            for (int k = toCheck.size() - 1; k >= 0; k--) {
                                Point p = toCheck.get(k);
                                grid[p.y + dy][p.x + dx] = grid[p.y][p.x];
                                grid[p.y][p.x] = '.';
                            }
                            rx = nx;
                            ry = ny;
                        }
                    }
                }
            }

            // Compute GPS coordinates based securely on the left bracket ']'
            long ans = 0;
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid[y].length; x++) {
                    if (grid[y][x] == '[') {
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