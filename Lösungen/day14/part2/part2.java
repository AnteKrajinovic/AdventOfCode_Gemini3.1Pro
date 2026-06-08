import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class part2 {
    static class Robot {
        int px, py, vx, vy;

        Robot(int px, int py, int vx, int vy) {
            this.px = px;
            this.py = py;
            this.vx = vx;
            this.vy = vy;
        }
    }

    public static void main(String[] args) {
        String inputFile = "input.txt"; // Ensure the input is saved in this file
        int width = 101;
        int height = 103;

        List<Robot> robots = new ArrayList<>();
        Pattern pattern = Pattern.compile("p=(-?\\d+),(-?\\d+) v=(-?\\d+),(-?\\d+)");

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    robots.add(new Robot(
                            Integer.parseInt(matcher.group(1)),
                            Integer.parseInt(matcher.group(2)),
                            Integer.parseInt(matcher.group(3)),
                            Integer.parseInt(matcher.group(4))
                    ));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading the file: " + e.getMessage());
            return;
        }

        // The sequence repeats every (width * height) seconds because 101 and 103 are prime.
        int maxSeconds = width * height;

        for (int time = 1; time <= maxSeconds; time++) {
            Set<String> positions = new HashSet<>();
            boolean overlap = false;

            for (Robot r : robots) {
                // Calculate position at the current second
                int x = (r.px + r.vx * time) % width;
                int y = (r.py + r.vy * time) % height;

                // Handle negative modulo results
                if (x < 0) x += width;
                if (y < 0) y += height;

                // If adding to the set fails, the position is already occupied (overlap)
                // We use string representation "x,y" as a simple unique key
                if (!positions.add(x + "," + y)) {
                    overlap = true;
                    break; // Early exit for this second if an overlap is found
                }
            }

            // If no robots overlapped, we likely found the tree!
            if (!overlap) {
                System.out.println("Fewest number of seconds to display the Easter egg: " + time);
                
                // Optional: Print the tree to the console to verify
                printGrid(positions, width, height);
                break;
            }
        }
    }

    // Helper method to draw the grid and show the Christmas tree
    private static void printGrid(Set<String> positions, int width, int height) {
        System.out.println("\nThe Easter Egg Picture:");
        for (int y = 0; y < height; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < width; x++) {
                if (positions.contains(x + "," + y)) {
                    sb.append("#");
                } else {
                    sb.append(".");
                }
            }
            System.out.println(sb.toString());
        }
    }
}