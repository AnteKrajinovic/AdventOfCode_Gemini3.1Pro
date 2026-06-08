//conversion of the python code to java

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class pytojava {

    public static boolean isSafe(int[] report) {
        if (report.length < 2) {
            return true;
        }
        
        boolean isIncreasing = true;
        boolean isDecreasing = true;
        boolean validDiffs = true;

        // Iterate through the array to check adjacent levels
        for (int i = 0; i < report.length - 1; i++) {
            int diff = report[i + 1] - report[i];
            
            // Check if it violates strictly increasing rule
            if (diff <= 0) {
                isIncreasing = false;
            }
            // Check if it violates strictly decreasing rule
            if (diff >= 0) {
                isDecreasing = false;
            }
            
            // Check if the difference is between 1 and 3 (inclusive)
            int absDiff = Math.abs(diff);
            if (absDiff < 1 || absDiff > 3) {
                validDiffs = false;
            }
        }

        // A report is safe if it's strictly increasing or decreasing AND all steps are valid
        return (isIncreasing || isDecreasing) && validDiffs;
    }

    public static void main(String[] args) {
        int safeCount = 0;

        // Read the input data from a file
        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                // Split the line by spaces and convert to an integer array
                String[] stringLevels = line.split("\\s+");
                int[] levels = new int[stringLevels.length];
                
                for (int i = 0; i < stringLevels.length; i++) {
                    levels[i] = Integer.parseInt(stringLevels[i]);
                }

                // Check safety and increment counter
                if (isSafe(levels)) {
                    safeCount++;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
            return;
        }

        System.out.println("Number of safe reports: " + safeCount);
    }
}
