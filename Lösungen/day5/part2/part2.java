import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class part2 {
    public static void main(String[] args) {
        // Change the file path if your input file is located elsewhere
        String filename = "input.txt";
        
        try {
            List<String> lines = Files.readAllLines(Paths.get(filename));
            Set<String> rules = new HashSet<>();
            List<List<Integer>> updates = new ArrayList<>();
            boolean isParsingRules = true;
            
            // Parse inputs into rules and print updates
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    isParsingRules = false;
                    continue;
                }
                if (isParsingRules) {
                    rules.add(line.trim());
                } else {
                    String[] parts = line.trim().split(",");
                    List<Integer> update = new ArrayList<>();
                    for (String p : parts) {
                        update.add(Integer.parseInt(p));
                    }
                    updates.add(update);
                }
            }
            
            int middlePageSum = 0;
            
            for (List<Integer> update : updates) {
                // Check if the current update is in the correct order
                boolean isValid = true;
                for (int i = 0; i < update.size(); i++) {
                    for (int j = i + 1; j < update.size(); j++) {
                        int a = update.get(i);
                        int b = update.get(j);
                        // If there is a rule that 'b' should be printed before 'a', it's invalid
                        if (rules.contains(b + "|" + a)) {
                            isValid = false;
                            break;
                        }
                    }
                    if (!isValid) break;
                }
                
                // If it is NOT in the correct order, we fix it and find the middle page
                if (!isValid) {
                    List<Integer> fixedUpdate = new ArrayList<>(update);
                    
                    // We can restore the right order using a simple Bubble Sort algorithm
                    // swapping adjacent elements if they break a page ordering rule
                    boolean changed;
                    do {
                        changed = false;
                        for (int i = 0; i < fixedUpdate.size() - 1; i++) {
                            int a = fixedUpdate.get(i);
                            int b = fixedUpdate.get(i + 1);
                            
                            // If 'b' is required to be placed before 'a', swap them
                            if (rules.contains(b + "|" + a)) {
                                fixedUpdate.set(i, b);
                                fixedUpdate.set(i + 1, a);
                                changed = true;
                            }
                        }
                    } while (changed);
                    
                    // After successfully sorting, find the middle element
                    int middleIndex = fixedUpdate.size() / 2;
                    middlePageSum += fixedUpdate.get(middleIndex);
                }
            }
            
            System.out.println("Part 2 Result: " + middlePageSum);
            
        } catch (IOException e) {
            System.err.println("Error reading the input file. Make sure 'input.txt' exists in the running directory.");
            e.printStackTrace();
        }
    }
}