import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class pytojava {
    public static void main(String[] args) {
        int width = 101;
        int height = 103;
        int seconds = 100;

        int midX = width / 2;
        int midY = height / 2;

        long q1 = 0, q2 = 0, q3 = 0, q4 = 0;

        Pattern pattern = Pattern.compile("p=(-?\\d+),(-?\\d+) v=(-?\\d+),(-?\\d+)");

        try (Scanner scanner = new Scanner(new File("input.txt"))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    int pX = Integer.parseInt(matcher.group(1));
                    int pY = Integer.parseInt(matcher.group(2));
                    int vX = Integer.parseInt(matcher.group(3));
                    int vY = Integer.parseInt(matcher.group(4));

                    // Math.floorMod replicates Python's modulo behavior for negative results
                    int fX = Math.floorMod(pX + vX * seconds, width);
                    int fY = Math.floorMod(pY + vY * seconds, height);

                    // Sort into quadrants, ignoring robots on the exact middle lines
                    if (fX < midX && fY < midY) {
                        q1++;
                    } else if (fX > midX && fY < midY) {
                        q2++;
                    } else if (fX < midX && fY > midY) {
                        q3++;
                    } else if (fX > midX && fY > midY) {
                        q4++;
                    }
                }
            }

            long safetyFactor = q1 * q2 * q3 * q4;
            System.out.println("The safety factor after " + seconds + " seconds is: " + safetyFactor);

        } catch (FileNotFoundException e) {
            System.out.println("Error: input.txt not found. Please ensure it is in the same directory.");
            e.printStackTrace();
        }
    }
}