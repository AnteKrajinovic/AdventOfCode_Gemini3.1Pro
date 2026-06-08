import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class part1 {
    public static void main(String[] args) {
        try {
            // 1. Read the corrupted memory from your input file
            // Make sure to save your input text into a file named "input.txt"
            String input = Files.readString(Path.of("input.txt"));

            // 2. Define the regex pattern
            // mul\( matches the literal "mul("
            // (\d{1,3}) captures a 1 to 3 digit number (Group 1 and Group 2)
            // , matches the literal comma
            // \) matches the closing parenthesis
            Pattern pattern = Pattern.compile("mul\\((\\d{1,3}),(\\d{1,3})\\)");
            Matcher matcher = pattern.matcher(input);

            long totalSum = 0;

            // 3. Find all matches in the input string
            while (matcher.find()) {
                // Extract the two numbers from the regex groups
                long x = Long.parseLong(matcher.group(1));
                long y = Long.parseLong(matcher.group(2));
                
                // Multiply and add to the total sum
                totalSum += (x * y);
            }

            // 4. Print the final result
            System.out.println("Total sum of valid multiplications: " + totalSum);

        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }
}