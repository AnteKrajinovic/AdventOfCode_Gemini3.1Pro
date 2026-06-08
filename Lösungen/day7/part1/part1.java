import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class part1 {
    public static void main(String[] args) {
        // You may need to change this path depending on where you save your input.txt
        String inputFilePath = "f:\\uni\\bachelor projekt\\day7\\part1\\input.txt";
        long totalCalibrationResult = 0;

        try (Scanner scanner = new Scanner(new File(inputFilePath))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                
                String[] parts = line.split(":");
                long targetValue = Long.parseLong(parts[0].trim());
                
                String[] numsStr = parts[1].trim().split("\\s+");
                long[] numbers = new long[numsStr.length];
                for (int i = 0; i < numsStr.length; i++) {
                    numbers[i] = Long.parseLong(numsStr[i]);
                }
                
                // Check if any combination of operators can evaluate to the target value
                if (canProduceTarget(targetValue, numbers, 1, numbers[0])) {
                    totalCalibrationResult += targetValue;
                }
            }
            System.out.println("Total Calibration Result: " + totalCalibrationResult);
            
        } catch (FileNotFoundException e) {
            System.err.println("Input file not found at: " + inputFilePath);
        }
    }

    private static boolean canProduceTarget(long target, long[] numbers, int currentIndex, long currentValue) {
        // Base case: we've used all numbers, check if the calculated value matches the target
        if (currentIndex == numbers.length) {
            return currentValue == target;
        }
        
        // 1. Try addition
        if (canProduceTarget(target, numbers, currentIndex + 1, currentValue + numbers[currentIndex])) {
            return true;
        }
        
        // 2. Try multiplication
        if (canProduceTarget(target, numbers, currentIndex + 1, currentValue * numbers[currentIndex])) {
            return true; // We don't continue searching if we found a match
        }
        
        // Neither configuration resulted in the target value
        return false;
    }
}