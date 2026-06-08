import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class part2 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        List<Integer> leftList = new ArrayList<>();
        // Using a Map to easily count occurrences in the right list
        Map<Integer, Integer> rightCounts = new HashMap<>();
        
        System.out.println("Paste your input below (Press Ctrl+Z and then Enter to finish):");
        
        // Read pairs of numbers
        while (scanner.hasNextInt()) {
            leftList.add(scanner.nextInt()); // Add to left list
            
            int rightNum = scanner.nextInt();
            // Increment the count for this number in the map
            rightCounts.put(rightNum, rightCounts.getOrDefault(rightNum, 0) + 1);
        }
        scanner.close();
        
        // Calculate the similarity score
        long similarityScore = 0;
        for (int leftNum : leftList) {
            // Get how many times this number appeared in the right list (0 if it didn't appear)
            int countInRight = rightCounts.getOrDefault(leftNum, 0);
            
            // Add (number * frequency) to the total score
            similarityScore += (long) leftNum * countInRight;
        }
        
        System.out.println("Similarity score: " + similarityScore);
    }
}
