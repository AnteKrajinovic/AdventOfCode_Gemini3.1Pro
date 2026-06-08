import java.util.HashMap;
import java.util.Map;

public class pytojava {

    public static long processStones(String inputStr, int blinks) {
        // Parse the initial input string into a frequency map
        Map<Long, Long> stones = new HashMap<>();
        for (String numStr : inputStr.trim().split("\\s+")) {
            long stone = Long.parseLong(numStr);
            // stones.merge: If key exists, add the value; otherwise initialize with 1L
            stones.merge(stone, 1L, Long::sum);
        }

        // Process blinks
        for (int i = 0; i < blinks; i++) {
            Map<Long, Long> newStones = new HashMap<>();

            for (Map.Entry<Long, Long> entry : stones.entrySet()) {
                long stone = entry.getKey();
                long count = entry.getValue();

                if (stone == 0) {
                    // Rule 1: 0 becomes 1
                    newStones.merge(1L, count, Long::sum);
                } else {
                    String stoneStr = String.valueOf(stone);
                    if (stoneStr.length() % 2 == 0) {
                        // Rule 2: Even number of digits, split in half
                        int mid = stoneStr.length() / 2;
                        long left = Long.parseLong(stoneStr.substring(0, mid));
                        long right = Long.parseLong(stoneStr.substring(mid));

                        newStones.merge(left, count, Long::sum);
                        newStones.merge(right, count, Long::sum);
                    } else {
                        // Rule 3: Multiply by 2024
                        newStones.merge(stone * 2024L, count, Long::sum);
                    }
                }
            }
            stones = newStones;
        }

        // Sum up the total number of stones
        long totalStones = 0;
        for (long count : stones.values()) {
            totalStones += count;
        }

        return totalStones;
    }

    public static void main(String[] args) {
        // Your puzzle input
        String inputData = "814 1183689 0 1 766231 4091 93836 46";
        
        // Calculate for 25 blinks
        long result = processStones(inputData, 25);
        System.out.println("Number of stones after 25 blinks: " + result);
    }
}