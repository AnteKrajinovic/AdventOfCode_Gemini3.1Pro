import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class pytojava {

    public static void main(String[] args) {
        String filePath = "input.txt";
        solve(filePath);
    }

    public static void solve(String filePath) {
        try {
            // Read the entire file content
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            
            // Normalize line endings to ensure consistent splitting
            content = content.replace("\r", "");
            
            // Split the input into blocks by double newlines
            String[] blocks = content.trim().split("\n\n");
            
            List<int[]> locks = new ArrayList<>();
            List<int[]> keys = new ArrayList<>();
            
            for (String block : blocks) {
                if (block.trim().isEmpty()) continue;
                
                String[] lines = block.split("\n");
                
                // A schematic is a lock if the top row is completely filled
                boolean isLock = lines[0].equals("#####");
                
                int[] heights = new int[5];
                
                // Check the 5 middle rows to calculate the pin/shape height for each column
                for (int col = 0; col < 5; col++) {
                    int h = 0;
                    for (int row = 1; row <= 5; row++) {
                        if (lines[row].charAt(col) == '#') {
                            h++;
                        }
                    }
                    heights[col] = h;
                }
                
                if (isLock) {
                    locks.add(heights);
                } else {
                    keys.add(heights);
                }
            }
            
            // Count how many lock/key pairs fit together
            int fitCount = 0;
            for (int[] lock : locks) {
                for (int[] key : keys) {
                    boolean fits = true;
                    // A key and lock fit if the sum of their heights in every column is <= 5
                    for (int i = 0; i < 5; i++) {
                        if (lock[i] + key[i] > 5) {
                            fits = false;
                            break;
                        }
                    }
                    if (fits) {
                        fitCount++;
                    }
                }
            }
            
            System.out.println("Number of unique lock/key pairs that fit: " + fitCount);
            
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
    }
}