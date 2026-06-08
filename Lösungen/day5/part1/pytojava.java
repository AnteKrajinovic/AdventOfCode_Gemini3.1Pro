import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class pytojava {
    
    public static void main(String[] args) {
        try {
            // Assumes input.txt is in the root of the workspace or adjust path accordingly
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            int answer = solve(lines);
            System.out.println("The sum of the middle page numbers is: " + answer);
        } catch (IOException e) {
            System.err.println("Could not read input.txt. Make sure the path is correct.");
            e.printStackTrace();
        }
    }

    public static int solve(List<String> lines) {
        List<int[]> rules = new ArrayList<>();
        List<List<Integer>> updates = new ArrayList<>();

        // Process line by line, bypassing any need for a blank line
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            // If the line has a '|', it's a rule
            if (line.contains("|")) {
                // Pipe is a special regex character in split(), so it needs escaping or splitting this way
                String[] parts = line.split("\\|");
                rules.add(new int[]{
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1])
                });
            }
            // Otherwise, if it has a comma, it's an update
            else if (line.contains(",")) {
                String[] parts = line.split(",");
                List<Integer> update = new ArrayList<>();
                for (String part : parts) {
                    update.add(Integer.parseInt(part.trim()));
                }
                updates.add(update);
            }
        }

        int totalMiddleSum = 0;

        // Check each update against all rules
        for (List<Integer> update : updates) {
            boolean isValid = true;
            for (int[] rule : rules) {
                int x = rule[0];
                int y = rule[1];
                
                int indexX = update.indexOf(x);
                int indexY = update.indexOf(y);
                
                // If both pages are in the update (index != -1), x must appear before y
                if (indexX != -1 && indexY != -1) {
                    if (indexX > indexY) {
                        isValid = false;
                        break;
                    }
                }
            }

            // If the update didn't violate any rules, add its middle page number
            if (isValid) {
                int middleIndex = update.size() / 2;
                totalMiddleSum += update.get(middleIndex);
            }
        }

        return totalMiddleSum;
    }
}