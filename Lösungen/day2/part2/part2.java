import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
public class part2 {

    public static void main(String[] args) {
        int safeCount = 0;

        try {
            // Read from input.txt file
            Scanner scanner = new Scanner(new File("input.txt"));
            
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");
                List<Integer> levels = new ArrayList<>();
                for (String part : parts) {
                    levels.add(Integer.parseInt(part));
                }

                if (isSafeWithDampener(levels)) {
                    safeCount++;
                }
            }
            
            scanner.close();
            System.out.println("Safe reports with Problem Dampener: " + safeCount);
            
        } catch (FileNotFoundException e) {
            System.out.println("Error: input.txt file not found. Please ensure the file exists in the correct directory.");
            e.printStackTrace();
        }
    }

    // Checks if the report is safe natively or by removing strictly one level
    private static boolean isSafeWithDampener(List<Integer> levels) {
        // First check: is it already safe?
        if (isSafe(levels)) {
            return true;
        }

        // Second check: Problem dampener - try removing one level at a time
        for (int i = 0; i < levels.size(); i++) {
            List<Integer> modifiedLevels = new ArrayList<>(levels);
            modifiedLevels.remove(i); // Remove the level at index i
            
            if (isSafe(modifiedLevels)) {
                return true;
            }
        }

        // Unsafe even with removing one level
        return false;
    }

    // Natively checks if a list of levels is safe (same logic as Part 1)
    private static boolean isSafe(List<Integer> levels) {
        if (levels.size() < 2) return true;

        boolean increasing = levels.get(1) > levels.get(0);

        for (int i = 0; i < levels.size() - 1; i++) {
            int diff = levels.get(i + 1) - levels.get(i);
            
            if (increasing) {
                // To be safe when increasing, diff must be 1, 2, or 3
                if (diff < 1 || diff > 3) return false;
            } else {
                // To be safe when decreasing, diff must be -1, -2, or -3
                if (diff > -1 || diff < -3) return false;
            }
        }

        return true;
    }
}
