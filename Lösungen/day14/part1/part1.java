import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class part1 {
    public static void main(String[] args) {
        String inputFile = "input.txt"; // Ensure the input is saved in this file
        int width = 101;
        int height = 103;
        int time = 100;

        int q1 = 0, q2 = 0, q3 = 0, q4 = 0;

        Pattern pattern = Pattern.compile("p=(-?\\d+),(-?\\d+) v=(-?\\d+),(-?\\d+)");

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    int p_x = Integer.parseInt(matcher.group(1));
                    int p_y = Integer.parseInt(matcher.group(2));
                    int v_x = Integer.parseInt(matcher.group(3));
                    int v_y = Integer.parseInt(matcher.group(4));

                    // Calculate position after `time` seconds
                    int final_x = (p_x + v_x * time) % width;
                    int final_y = (p_y + v_y * time) % height;

                    // Handle negative modulo results
                    if (final_x < 0) final_x += width;
                    if (final_y < 0) final_y += height;

                    // Check quadrants
                    if (final_x < width / 2 && final_y < height / 2) {
                        q1++;
                    } else if (final_x > width / 2 && final_y < height / 2) {
                        q2++;
                    } else if (final_x < width / 2 && final_y > height / 2) {
                        q3++;
                    } else if (final_x > width / 2 && final_y > height / 2) {
                        q4++;
                    }
                }
            }

            long safetyFactor = (long) q1 * q2 * q3 * q4;
            System.out.println("Safety Factor: " + safetyFactor);

        } catch (IOException e) {
            System.out.println("Error reading the file: " + e.getMessage());
        }
    }
}