import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class part1 {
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
            
            int possibleCount = 0;
            Map<String, Boolean> memo = new HashMap<>();
            
            // Read desired designs and check if they are possible
            while (scanner.hasNextLine()) {
                String design = scanner.nextLine().trim();
                if (design.isEmpty()) continue;
                
                if (isPossible(design, patterns, memo)) {
                    possibleCount++;
                }
            }
            
            System.out.println("Possible designs: " + possibleCount);
            scanner.close();
            
        } catch (FileNotFoundException e) {
            System.err.println("Could not find input.txt");
            e.printStackTrace();
        }
    }
    
    private static boolean isPossible(String design, String[] patterns, Map<String, Boolean> memo) {
        // Base case: if the design is fully matched
        if (design.isEmpty()) {
            return true;
        }
        // Return cached result if already computed
        if (memo.containsKey(design)) {
            return memo.get(design);
        }
        
        // Try matching all patterns at the start of the design
        for (String pattern : patterns) {
            if (design.startsWith(pattern)) {
                // Recursively check the rest of the design
                if (isPossible(design.substring(pattern.length()), patterns, memo)) {
                    memo.put(design, true);
                    return true;
                }
            }
        }
        
        // No combination worked
        memo.put(design, false);
        return false;
    }
}