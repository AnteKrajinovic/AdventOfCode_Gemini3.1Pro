package day2.part2;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class pytojava {

    // Checks if a report is safe based on the original strict rules.
    public static boolean isSafe(List<Integer> report) {
        if (report.size() < 2) {
            return true;
        }

        boolean isIncreasing = true;
        boolean isDecreasing = true;
        boolean validDiffs = true;

        for (int i = 0; i < report.size() - 1; i++) {
            int diff = report.get(i + 1) - report.get(i);

            if (diff <= 0) {
                isIncreasing = false;
            }
            if (diff >= 0) {
                isDecreasing = false;
            }

            int absDiff = Math.abs(diff);
            if (absDiff < 1 || absDiff > 3) {
                validDiffs = false;
            }
        }

        return (isIncreasing || isDecreasing) && validDiffs;
    }

    // Checks if a report is safe, either strictly or by removing a single level.
    public static boolean isSafeWithDampener(List<Integer> report) {
        // First, check if it's already safe without removing any levels
        if (isSafe(report)) {
            return true;
        }

        // If not safe, try removing each level one by one
        for (int i = 0; i < report.size(); i++) {
            // Create a new list excluding the current element at index i
            List<Integer> modifiedReport = new ArrayList<>(report);
            modifiedReport.remove(i);

            // If any of these modified reports is safe, the original report is safe via the dampener
            if (isSafe(modifiedReport)) {
                return true;
            }
        }

        // If we've tried removing every single element and it's still unsafe
        return false;
    }

    public static void main(String[] args) {
        int safeCount = 0;

        // Note: Make sure "input.txt" is in the correct working directory, 
        // or provide an absolute path like "f:\\uni\\bachelor projekt\\day2\\part2\\input.txt"
        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                // Parse the line into a List of Integers
                String[] stringLevels = line.split("\\s+");
                List<Integer> levels = new ArrayList<>();
                for (String s : stringLevels) {
                    levels.add(Integer.parseInt(s));
                }

                // Check safety with the Problem Dampener
                if (isSafeWithDampener(levels)) {
                    safeCount++;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
            return;
        }

        System.out.println("Number of safe reports with Problem Dampener: " + safeCount);
    }
}
