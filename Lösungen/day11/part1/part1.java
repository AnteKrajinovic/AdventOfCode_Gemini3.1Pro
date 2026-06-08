import java.util.HashMap;
import java.util.Map;

public class part1 {

    public static void main(String[] args) {
        // Your provided puzzle input
        String input = "814 1183689 0 1 766231 4091 93836 46";

        // To read from an input.txt file instead, you can uncomment the line below:
        // try { input = Files.readString(Paths.get("input.txt")); } catch (Exception e) {}

        // Map to keep track of how many of each stone we have
        Map<Long, Long> counts = new HashMap<>();
        
        // Parse the initial stones into our frequency map
        for (String s : input.trim().split("\\s+")) {
            long num = Long.parseLong(s);
            counts.put(num, counts.getOrDefault(num, 0L) + 1L);
        }

        int blinks = 25;

        // Process each blink
        for (int i = 0; i < blinks; i++) {
            Map<Long, Long> nextCounts = new HashMap<>();

            for (Map.Entry<Long, Long> entry : counts.entrySet()) {
                long stone = entry.getKey();
                long count = entry.getValue();

                if (stone == 0) {
                    // Rule 1: 0 becomes 1
                    nextCounts.put(1L, nextCounts.getOrDefault(1L, 0L) + count);
                } else {
                    String strStone = String.valueOf(stone);
                    
                    if (strStone.length() % 2 == 0) {
                        // Rule 2: Even number of digits splits into two stones
                        int mid = strStone.length() / 2;
                        long left = Long.parseLong(strStone.substring(0, mid));
                        long right = Long.parseLong(strStone.substring(mid));
                        
                        // Long.parseLong automatically handles leading zeros correctly (e.g. "00" -> 0)
                        nextCounts.put(left, nextCounts.getOrDefault(left, 0L) + count);
                        nextCounts.put(right, nextCounts.getOrDefault(right, 0L) + count);
                    } else {
                        // Rule 3: Multiply by 2024
                        long newNum = stone * 2024L;
                        nextCounts.put(newNum, nextCounts.getOrDefault(newNum, 0L) + count);
                    }
                }
            }
            
            // Move to the next generation
            counts = nextCounts;
        }

        // Sum up the total count of all stones
        long totalStones = 0;
        for (long count : counts.values()) {
            totalStones += count;
        }

        System.out.println("Total stones after " + blinks + " blinks: " + totalStones);
    }
}