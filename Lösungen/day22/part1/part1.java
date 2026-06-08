import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class part1 {
    public static void main(String[] args) {
        long totalSum = 0;
        
        // Assuming input.txt is in the same directory
        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                long secret = Long.parseLong(line);
                
                // Simulate 2000 iterations for each buyer
                for (int i = 0; i < 2000; i++) {
                    secret = nextSecret(secret);
                }
                
                totalSum += secret;
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }
        
        System.out.println("Sum of the 2000th secret numbers: " + totalSum);
    }

    private static long nextSecret(long secret) {
        // Step 1: Multiply by 64, mix, prune
        secret = (secret ^ (secret * 64)) % 16777216;
        // Step 2: Divide by 32, mix, prune
        secret = (secret ^ (secret / 32)) % 16777216;
        // Step 3: Multiply by 2048, mix, prune
        secret = (secret ^ (secret * 2048)) % 16777216;
        
        return secret;
    }
}