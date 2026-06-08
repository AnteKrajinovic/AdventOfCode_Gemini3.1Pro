import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class part1 {
    public static void main(String[] args) throws IOException {
        // Read the input from input.txt located in the same directory
        String input = new String(Files.readAllBytes(Paths.get("f:\\uni\\bachelor projekt\\day15\\part1\\input.txt")));
        String[] parts = input.split("\r?\n\r?\n");
        if (parts.length < 2) return;

        // Parse the map
        String[] mapLines = parts[0].split("\r?\n");
        char[][] map = new char[mapLines.length][];
        int rX = -1, rY = -1;
        
        for (int i = 0; i < mapLines.length; i++) {
            map[i] = mapLines[i].toCharArray();
            for (int j = 0; j < map[i].length; j++) {
                if (map[i][j] == '@') {
                    rY = i;
                    rX = j;
                }
            }
        }

        // Parse the moves, removing any newline characters
        String moves = parts[1].replace("\n", "").replace("\r", "");

        // Simulate movements
        for (char move : moves.toCharArray()) {
            int dx = 0, dy = 0;
            switch (move) {
                case '^': dy = -1; break;
                case 'v': dy = 1; break;
                case '<': dx = -1; break;
                case '>': dx = 1; break;
            }

            int nY = rY + dy;
            int nX = rX + dx;

            if (map[nY][nX] == '.') {
                // If the next tile is empty, just move the robot
                map[nY][nX] = '@';
                map[rY][rX] = '.';
                rY = nY;
                rX = nX;
            } else if (map[nY][nX] == 'O') {
                // If the next tile is a box, check if there's an empty space to push into
                int cY = nY;
                int cX = nX;
                while (map[cY][cX] == 'O') {
                    cY += dy;
                    cX += dx;
                }
                
                if (map[cY][cX] == '.') {
                    // Push the boxes
                    map[cY][cX] = 'O';
                    map[nY][nX] = '@';
                    map[rY][rX] = '.';
                    rY = nY;
                    rX = nX;
                }
                // If it was a '#', nothing moves
            }
        }

        // Calculate the sum of all boxes' GPS coordinates
        long sum = 0;
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[i].length; j++) {
                if (map[i][j] == 'O') {
                    sum += 100L * i + j;
                }
            }
        }
        
        System.out.println(sum);
    }
}