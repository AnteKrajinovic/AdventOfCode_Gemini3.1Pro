import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class pytojava {

    public static void main(String[] args) {
        List<String> lines;
        try {
            // Read all lines from input.txt in the current directory
            lines = Files.readAllLines(Paths.get("input.txt"));
        } catch (IOException e) {
            System.out.println("Error: Could not find or read 'input.txt'. Please ensure the file is in the same directory.");
            return;
        }

        List<int[]> rulesList = new ArrayList<>();
        Set<String> rulesSet = new HashSet<>();
        List<List<Integer>> updates = new ArrayList<>();

        // Parse lines appropriately based on their content
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            if (line.contains("|")) {
                String[] parts = line.split("\\|");
                int x = Integer.parseInt(parts[0]);
                int y = Integer.parseInt(parts[1]);
                rulesList.add(new int[]{x, y});
                rulesSet.add(x + "|" + y); // Storing as String for easy O(1) lookup during sorting
            } else if (line.contains(",")) {
                String[] parts = line.split(",");
                List<Integer> update = new ArrayList<>();
                for (String part : parts) {
                    update.add(Integer.parseInt(part.trim()));
                }
                updates.add(update);
            }
        }

        int totalMiddleSum = 0;

        for (List<Integer> update : updates) {
            // We only care about the incorrectly ordered updates for Part 2
            if (!isOrdered(update, rulesList)) {
                // Sort the invalid update according to the rules
                fixUpdate(update, rulesSet);

                // Find the middle element and add to sum
                int midIndex = update.size() / 2;
                totalMiddleSum += update.get(midIndex);
            }
        }

        System.out.println("Sum of middle page numbers of corrected updates: " + totalMiddleSum);
    }

    // Checks if a given update sequence follows all the rules
    private static boolean isOrdered(List<Integer> update, List<int[]> rules) {
        Map<Integer, Integer> positions = new HashMap<>();
        for (int i = 0; i < update.size(); i++) {
            positions.put(update.get(i), i);
        }

        for (int[] rule : rules) {
            int x = rule[0];
            int y = rule[1];
            
            // If both rule elements are in the update sequence
            if (positions.containsKey(x) && positions.containsKey(y)) {
                // If X appears after Y, the order is broken
                if (positions.get(x) > positions.get(y)) {
                    return false;
                }
            }
        }
        return true;
    }

    // Sorts the update sequence using a custom comparator based on the rules
    private static void fixUpdate(List<Integer> update, Set<String> rulesSet) {
        update.sort((a, b) -> {
            if (rulesSet.contains(a + "|" + b)) {
                return -1; // a comes before b
            }
            if (rulesSet.contains(b + "|" + a)) {
                return 1;  // b comes before a
            }
            return 0;      // no specific rule
        });
    }
}