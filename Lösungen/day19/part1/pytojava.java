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
            
            int possibleCount = 0;

            // Designs start from line 3 (index 2 due to 0-based indexing)
            for (int i = 2; i < lines.size(); i++) {
                String design = lines.get(i);
                
                // Skip any accidental empty lines
                if (design.isBlank()) {
                    continue;
                }
                
                // Memoization map for the current design
                Map<String, Boolean> memo = new HashMap<>();
                
                if (canMake(design, patterns, memo)) {
                    possibleCount++;
                }
            }

            System.out.println("Possible designs: " + possibleCount);

        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    /**
     * Recursively checks if the remaining design string can be formed using the given patterns.
     */
    private static boolean canMake(String design, String[] patterns, Map<String, Boolean> memo) {
        // Base case: if the design string is empty, we matched everything successfully
        if (design.isEmpty()) {
            return true;
        }
        
        // Return cached result if we've already evaluated this sub-design
        if (memo.containsKey(design)) {
            return memo.get(design);
        }

        // Try matching each available pattern as a prefix
        for (String pattern : patterns) {
            if (design.startsWith(pattern)) {
                // If the pattern matches the start, recurse on the remaining part of the string
                if (canMake(design.substring(pattern.length()), patterns, memo)) {
                    memo.put(design, true);
                    return true;
                }
            }
        }

        // If no combination of patterns works, cache the failure and return false
        memo.put(design, false);
        return false;
    }
}