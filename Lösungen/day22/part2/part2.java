import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

public class part2 {
    public static void main(String[] args) {
        // Because the price change between consecutive prices is always between -9 and 9, 
        // there are 19 possible values for each change (+9 translates range to 0-18).
        // For a sequence of 4 changes, there are at most 19^4 = 130,321 possible sequences.
        int[] globalTotals = new int[130321];
        
        // We use an array to track if a specific buyer has already seen a sequence of changes
        // so that we only count the *first* occurrence of any sequence for each buyer.
        int[] seenByBuyer = new int[130321];
        Arrays.fill(seenByBuyer, -1);
        
        int maxBananas = 0;

        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            int buyerId = 0;
            
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                long secret = Long.parseLong(line);
                
                // Track 2001 prices for this buyer (initial price + 2000 new prices)
                int[] prices = new int[2001];
                prices[0] = (int) (secret % 10);
                
                for (int i = 1; i <= 2000; i++) {
                    secret = nextSecret(secret);
                    prices[i] = (int) (secret % 10);
                }
                
                // Loop through the sequence of price changes 4 at a time
                for (int i = 4; i <= 2000; i++) {
                    int c1 = prices[i - 3] - prices[i - 4] + 9;
                    int c2 = prices[i - 2] - prices[i - 3] + 9;
                    int c3 = prices[i - 1] - prices[i - 2] + 9;
                    int c4 = prices[i] - prices[i - 1] + 9;
                    
                    // Base-19 encode the 4 changes into a single unique index
                    int seqIndex = c1 * 6859 + c2 * 361 + c3 * 19 + c4;
                    
                    // If we haven't processed this sequence for the current buyer yet
                    if (seenByBuyer[seqIndex] != buyerId) {
                        seenByBuyer[seqIndex] = buyerId;                   // Mark as seen for this buyer
                        globalTotals[seqIndex] += prices[i];               // Add bananas to global totals
                        
                        // Keep track of the current maximum bananas a sequence yields
                        if (globalTotals[seqIndex] > maxBananas) {
                            maxBananas = globalTotals[seqIndex];
                        }
                    }
                }
                
                buyerId++;
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }
        
        System.out.println("Most bananas you can get: " + maxBananas);
    }

    private static long nextSecret(long secret) {
        secret = (secret ^ (secret * 64)) % 16777216;
        secret = (secret ^ (secret / 32)) % 16777216;
        secret = (secret ^ (secret * 2048)) % 16777216;
        
        return secret;
    }
}