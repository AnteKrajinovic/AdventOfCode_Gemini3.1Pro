import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class pytojava {

    // A simple record to hold sequences of 4 price changes
    record ChangeSeq(int c1, int c2, int c3, int c4) {}

    public static long nextSecret(long secret) {
        // Step 1: Multiply by 64, mix, and prune
        secret = (secret ^ (secret * 64)) % 16777216;
        
        // Step 2: Divide by 32, round down, mix, and prune
        secret = (secret ^ (secret / 32)) % 16777216;
        
        // Step 3: Multiply by 2048, mix, and prune
        secret = (secret ^ (secret * 2048)) % 16777216;
        
        return secret;
    }

    public static void main(String[] args) {
        Map<ChangeSeq, Integer> globalScores = new HashMap<>();

        // Assuming input.txt is in the same directory
        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                long secret = Long.parseLong(line);
                
                int[] prices = new int[2001];
                prices[0] = (int) (secret % 10);
                
                int[] changes = new int[2000];

                // Generate the next 2000 secret numbers and prices
                for (int i = 0; i < 2000; i++) {
                    secret = nextSecret(secret);
                    prices[i + 1] = (int) (secret % 10);
                    changes[i] = prices[i + 1] - prices[i];
                }

                // Track which 4-change sequences we've already seen for THIS buyer
                Set<ChangeSeq> seen = new HashSet<>();

                // Check every 4-consecutive-change window
                for (int i = 0; i < changes.length - 3; i++) {
                    ChangeSeq seq = new ChangeSeq(changes[i], changes[i+1], changes[i+2], changes[i+3]);
                    
                    // The monkey only sells the FIRST time it sees a sequence per buyer
                    if (!seen.contains(seq)) {
                        seen.add(seq);
                        
                        // The price the monkey sells at is the one immediately following the 4 changes
                        int price = prices[i + 4];
                        globalScores.put(seq, globalScores.getOrDefault(seq, 0) + price);
                    }
                }
            }

            // Find the maximum bananas we can get from the best sequence
            int maxBananas = 0;
            for (int score : globalScores.values()) {
                if (score > maxBananas) {
                    maxBananas = score;
                }
            }

            System.out.println("The most bananas you can get is: " + maxBananas);

        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Error parsing a number in the file: " + e.getMessage());
        }
    }
}