import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class part2 {
    public static void main(String[] args) {
        try {
            // Read from input.txt in the same directory
            File file = new File("input.txt");
            Scanner scanner = new Scanner(file);
            
            if (!scanner.hasNextLine()) {
                scanner.close();
                return;
            }
            
            // First line contains the available towel patterns
            String firstLine = scanner.nextLine();
            String[] patterns = firstLine.split(", ");
            
            // Skip the blank line
            if (scanner.hasNextLine()) {
                scanner.nextLine(); 
            }
            
            long totalWays = 0;
            // Use Long as combinations can exceed Integer.MAX_VALUE
            Map<String, Long> memo = new HashMap<>();
            
            // Read desired designs and calculate the combinations
            while (scanner.hasNextLine()) {
                String design = scanner.nextLine().trim();
                if (design.isEmpty()) continue;
                
                totalWays += countWays(design, patterns, memo);
            }
            
            System.out.println("Total ways to make all designs: " + totalWays);
            scanner.close();
            
        } catch (FileNotFoundException e) {
            System.err.println("Could not find input.txt");
            e.printStackTrace();
        }
    }
    
    private static long countWays(String design, String[] patterns, Map<String, Long> memo) {
        // Base case: 1 valid way to arrange an empty design (all parts matched)
        if (design.isEmpty()) {
            return 1L;
        }
        
        // Return cached result if already computed
        if (memo.containsKey(design)) {
            return memo.get(design);
        }
        
        long waysCount = 0;
        
        // Calculate possible combinations by matching valid patterns
        for (String pattern : patterns) {
            if (design.startsWith(pattern)) {
                // Recursively check combinations for the remainder of the design
                waysCount += countWays(design.substring(pattern.length()), patterns, memo);
            }
        }
        
        // Save the result to our map to quickly retrieve it next time
        memo.put(design, waysCount);
        return waysCount;
    }
}