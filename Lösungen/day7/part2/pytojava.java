import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class pytojava {

    public static void main(String[] args) {
        String fileName = "input.txt";
        long totalCalibrationResult = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                // Parse the target value and the numbers
                String[] parts = line.split(":");
                long testVal = Long.parseLong(parts[0].trim());
                
                String[] numStrings = parts[1].trim().split("\\s+");
                long[] nums = new long[numStrings.length];
                for (int i = 0; i < numStrings.length; i++) {
                    nums[i] = Long.parseLong(numStrings[i]);
                }

                // Keep track of all possible results evaluating strictly left-to-right
                List<Long> possibleValues = new ArrayList<>();
                possibleValues.add(nums[0]);

                for (int i = 1; i < nums.length; i++) {
                    long num = nums[i];
                    List<Long> nextValues = new ArrayList<>();
                    
                    for (long val : possibleValues) {
                        // 1. Addition
                        if (val + num <= testVal) {
                            nextValues.add(val + num);
                        }
                        
                        // 2. Multiplication
                        if (val * num <= testVal) {
                            nextValues.add(val * num);
                        }

                        // 3. Concatenation (||)
                        String concatStr = String.valueOf(val) + String.valueOf(num);
                        long concatVal = Long.parseLong(concatStr);
                        if (concatVal <= testVal) {
                            nextValues.add(concatVal);
                        }
                    }
                    possibleValues = nextValues;
                }

                // If the target value is reachable, add it to our total
                if (possibleValues.contains(testVal)) {
                    totalCalibrationResult += testVal;
                }
            }
            
            System.out.println("Total calibration result: " + totalCalibrationResult);
            
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }
}