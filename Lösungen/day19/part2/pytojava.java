import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class pytojava {

    public static void main(String[] args) {
        try {
            // Read all lines from input.txt
            List<String> lines = Files.readAllLines(Path.of("input.txt"));
            
            if (lines.isEmpty()) {
                System.out.println("Input file is empty.");
                return;
            }

            // The first line contains the available patterns
            String[] patterns = lines.get(0).split(", ");
            
            // Use 'long' for the total ways to prevent integer overflow
            long totalWays = 0;

            // We can use a single memoization map for all designs to share overlapping suffix calculations
            Map<String, Long> memo = new HashMap<>();

            // Designs start from line 3 (index 2 due to 0-based indexing)
            for (int i = 2; i < lines.size(); i++) {
                String design = lines.get(i);
                
                // Skip any accidental empty lines
                if (design.isBlank()) {
                    continue;
                }
                
                totalWays += countWays(design, patterns, memo);
            }

            System.out.println("Total different ways: " + totalWays);

        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    /**
     * Recursively counts the number of ways the remaining design string can be formed.
     */
    private static long countWays(String design, String[] patterns, Map<String, Long> memo) {
        // Base case: 1 way to make an empty string (use zero towels)
        if (design.isEmpty()) {
            return 1L;
        }
        
        // Return cached result if we've already evaluated this sub-design
        if (memo.containsKey(design)) {
            return memo.get(design);
        }

        long ways = 0;

        // Try matching each available pattern as a prefix
        for (String pattern : patterns) {
            if (design.startsWith(pattern)) {
                // Add up the number of ways to form the rest of the string
                ways += countWays(design.substring(pattern.length()), patterns, memo);
            }
        }

        // Cache the calculated ways for this specific design remainder and return it
        memo.put(design, ways);
        return ways;
    }
}