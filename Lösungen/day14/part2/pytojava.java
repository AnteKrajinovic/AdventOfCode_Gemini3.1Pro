import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class pytojava {
    
    // Helper class to store robot data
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
        int width = 101;
        int height = 103;
        List<Robot> robots = new ArrayList<>();

        Pattern pattern = Pattern.compile("p=(-?\\d+),(-?\\d+) v=(-?\\d+),(-?\\d+)");

        // Read the input
        try (Scanner scanner = new Scanner(new File("input.txt"))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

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
        } catch (FileNotFoundException e) {
            System.out.println("Error: input.txt not found. Please ensure it is in the same directory.");
            e.printStackTrace();
            return;
        }

        // The maximum possible unique ticks before the pattern perfectly repeats 
        // is width * height (101 * 103 = 10403)
        int maxSeconds = width * height;

        for (int seconds = 0; seconds < maxSeconds; seconds++) {
            // Using a 2D boolean array is much faster than a Set in Java for coordinate checking
            boolean[][] positions = new boolean[height][width];
            boolean overlap = false;

            for (Robot robot : robots) {
                // Calculate the current position of the robot for this second
                int fX = Math.floorMod(robot.px + robot.vx * seconds, width);
                int fY = Math.floorMod(robot.py + robot.vy * seconds, height);

                // If the position is already true, we have an overlap
                if (positions[fY][fX]) {
                    overlap = true;
                    break;
                }

                positions[fY][fX] = true;
            }

            // If there are no overlapping robots, we likely found our Easter egg!
            if (!overlap) {
                System.out.println("The robots display the Easter egg at exactly " + seconds + " seconds.");
                System.out.println("\nMap:");
                
                // Draw the tree
                for (int y = 0; y < height; y++) {
                    StringBuilder row = new StringBuilder();
                    for (int x = 0; x < width; x++) {
                        if (positions[y][x]) {
                            row.append("#");
                        } else {
                            row.append(".");
                        }
                    }
                    System.out.println(row.toString());
                }
                
                break; // Stop simulating once we find it
            }
        }
    }
}