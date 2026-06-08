import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class part1 {
    public static void main(String[] args) {
        // You can paste your puzzle input when prompted, then press Ctrl+Z (Windows) or Ctrl+D (Mac/Linux) followed by Enter to end the input.
        Scanner scanner = new Scanner(System.in);
        
        List<Integer> leftList = new ArrayList<>();
        List<Integer> rightList = new ArrayList<>();
        
        System.out.println("Paste your input below (End with EOF):");
        
        // Read pairs of numbers
        while (scanner.hasNextInt()) {
            leftList.add(scanner.nextInt());
            rightList.add(scanner.nextInt());
        }
        scanner.close();
        
        // The lists must be the same size
        if (leftList.size() != rightList.size()) {
            System.err.println("Error: The lists have different sizes!");
            return;
        }

        // 1. Sort both lists from smallest to largest
        Collections.sort(leftList);
        Collections.sort(rightList);
        
        // 2. Measure the distances between elements and calculate the sum
        long totalDistance = 0;
        for (int i = 0; i < leftList.size(); i++) {
            int leftNum = leftList.get(i);
            int rightNum = rightList.get(i);
            totalDistance += Math.abs(leftNum - rightNum);
        }
        
        System.out.println("Total distance: " + totalDistance);
    }
}