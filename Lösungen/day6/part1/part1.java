import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class part1 {

    public static void main(String[] args) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            if (lines.isEmpty()) {
                System.out.println("Input is empty.");
                return;
            }
            int rows = lines.size();
            int cols = lines.get(0).length();
            
            int r = -1, c = -1;
            int dir = 0; // 0=up, 1=right, 2=down, 3=left
            
            // Find the guard's starting position and direction
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    char ch = lines.get(i).charAt(j);
                    if (ch == '^') { r = i; c = j; dir = 0; break; }
                    else if (ch == '>') { r = i; c = j; dir = 1; break; }
                    else if (ch == 'v') { r = i; c = j; dir = 2; break; }
                    else if (ch == '<') { r = i; c = j; dir = 3; break; }
                }
                if (r != -1) break;
            }
            
            if (r == -1) {
                System.out.println("Guard not found.");
                return;
            }

            Set<String> visited = new HashSet<>();
            visited.add(r + "," + c);
            
            int[] dr = {-1, 0, 1, 0};
            int[] dc = {0, 1, 0, -1};
            
            while (true) {
                int nr = r + dr[dir];
                int nc = c + dc[dir];
                
                // Check if the guard leaves the map
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                    break;
                }
                
                // If there's an obstacle, turn right 90 degrees
                if (lines.get(nr).charAt(nc) == '#') {
                    dir = (dir + 1) % 4;
                } else {
                    // Otherwise, move forward
                    r = nr;
                    c = nc;
                    visited.add(r + "," + c);
                }
            }
            
            System.out.println("Distinct positions visited: " + visited.size());
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}