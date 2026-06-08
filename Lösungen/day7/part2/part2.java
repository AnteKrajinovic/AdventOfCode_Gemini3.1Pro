import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class part2 {
    public static void main(String[] args) {
        String inputFilePath = "f:\\uni\\bachelor projekt\\day7\\part2\\input.txt";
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
                
                // Start the check with the first element acting as the initial current value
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
        // Optimization: all operators (+, *, ||) strictly increase the value
        // If we exceed the target early, prune this branch to reduce runtime heavily
        if (currentValue > target) {
            return false;
        }

        // Base case: we've used all numbers, check if it matches the target
        if (currentIndex == numbers.length) {
            return currentValue == target;
        }
        
        long nextNum = numbers[currentIndex];

        // 1. Try addition
        if (canProduceTarget(target, numbers, currentIndex + 1, currentValue + nextNum)) {
            return true;
        }
        
        // 2. Try multiplication
        if (canProduceTarget(target, numbers, currentIndex + 1, currentValue * nextNum)) {
            return true;
        }
        
        // 3. Try concatenation (||)
        long concatenatedValue = concatenate(currentValue, nextNum);
        if (canProduceTarget(target, numbers, currentIndex + 1, concatenatedValue)) {
            return true;
        }
        
        // No valid configurations found
        return false;
    }
    
    /**
     * Mathematically concatenates two longs (e.g., 12 and 345 becomes 12345)
     * This avoids costly String allocation/parsing delays inside a heavy recursion tree.
     */
    private static long concatenate(long left, long right) {
        if (right == 0) return left * 10;
        
        long multiplier = 1;
        long temp = right;
        
        while (temp > 0) {
            multiplier *= 10;
            temp /= 10;
        }
        
        return left * multiplier + right;
    }
}