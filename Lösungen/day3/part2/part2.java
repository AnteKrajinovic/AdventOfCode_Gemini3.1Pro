package day3.part2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class part2 {
    public static void main(String[] args) {
        try {
            // Read the corrupted memory from your input file. 
            // Adjust the path if your input.txt is located elsewhere
            String input = Files.readString(Path.of("input.txt"));

            // Define the regex pattern to match ANY of the three valid instructions:
            // 1. mul(X,Y) -> captures X in group 1, Y in group 2
            // 2. do()
            // 3. don't()
            Pattern pattern = Pattern.compile("mul\\((\\d{1,3}),(\\d{1,3})\\)|do\\(\\)|don't\\(\\)");
            Matcher matcher = pattern.matcher(input);

            long totalSum = 0;
            boolean isEnabled = true; // Instructions are enabled at the beginning

            // Find all matches in the exact order they appear in the string
            while (matcher.find()) {
                String fullMatch = matcher.group();

                if (fullMatch.equals("do()")) {
                    // Re-enable combinations
                    isEnabled = true;
                } else if (fullMatch.equals("don't()")) {
                    // Disable combinations
                    isEnabled = false;
                } else if (fullMatch.startsWith("mul") && isEnabled) {
                    // It's a mul(X,Y) instruction and we are currently enabled
                    // group(1) and group(2) safely contain our numbers
                    long x = Long.parseLong(matcher.group(1));
                    long y = Long.parseLong(matcher.group(2));
                    
                    totalSum += (x * y);
                }
            }

            // Print the final result
            System.out.println("Total sum of enabled multiplications: " + totalSum);

        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }
}