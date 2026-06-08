import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class part1 {
    public static void main(String[] args) {
        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            List<int[]> rules = new ArrayList<>();

            // Read until the empty line dividing the rules and the updates
            while ((line = br.readLine()) != null && !line.trim().isEmpty()) {
                String[] parts = line.split("\\|");
                rules.add(new int[] { Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) });
            }

            int middlePageSum = 0;

            // Read the updates section
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;

                String[] parts = line.split(",");
                int[] update = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    update[i] = Integer.parseInt(parts[i].trim());
                }

                // Map each page number to its index/position in the current update
                Map<Integer, Integer> positions = new HashMap<>();
                for (int i = 0; i < update.length; i++) {
                    positions.put(update[i], i);
                }

                boolean isCorrectlyOrdered = true;

                // Validate against all applicable rules
                for (int[] rule : rules) {
                    // Check if both pages defined in the rule exist in the current update
                    if (positions.containsKey(rule[0]) && positions.containsKey(rule[1])) {
                        // If the first page is printed AFTER the second page, it violates the rule
                        if (positions.get(rule[0]) > positions.get(rule[1])) {
                            isCorrectlyOrdered = false;
                            break;
                        }
                    }
                }

                // Add the middle page number if the update order was valid
                if (isCorrectlyOrdered) {
                    middlePageSum += update[update.length / 2];
                }
            }

            System.out.println("Sum of middle page numbers: " + middlePageSum);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}