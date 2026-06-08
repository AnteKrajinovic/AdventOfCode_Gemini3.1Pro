import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class part1 {
    public static void main(String[] args) {
        String inputFile = "input.txt"; // Make sure your input file is named input.txt

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line = br.readLine();
            if (line == null || line.trim().isEmpty()) {
                return;
            }
            
            line = line.trim();

            // Step 1: Parse the disk map
            ArrayList<Integer> disk = new ArrayList<>();
            int fileId = 0;
            boolean isFile = true;
            
            for (int i = 0; i < line.length(); i++) {
                int length = line.charAt(i) - '0';
                if (isFile) {
                    for (int j = 0; j < length; j++) {
                        disk.add(fileId);
                    }
                    fileId++;
                } else {
                    for (int j = 0; j < length; j++) {
                        disk.add(-1); // Use -1 to represent free space
                    }
                }
                isFile = !isFile;
            }
            
            // Step 2: Compact the disk
            int left = 0;
            int right = disk.size() - 1;
            
            while (left < right) {
                // Find the leftmost free space
                if (disk.get(left) != -1) {
                    left++;
                    continue;
                }
                // Find the rightmost file block
                if (disk.get(right) == -1) {
                    right--;
                    continue;
                }
                
                // Move the file block to the free space
                disk.set(left, disk.get(right));
                disk.set(right, -1);
                
                left++;
                right--;
            }
            
            // Step 3: Calculate the resulting checksum
            long checksum = 0;
            for (int i = 0; i < disk.size(); i++) {
                int id = disk.get(i);
                if (id != -1) {
                    checksum += (long) i * id;
                } else {
                    // After compacting, all remaining file blocks are contiguous,
                    // so we could technically break here, but we'll stick to the logic.
                    break;
                }
            }
            
            System.out.println("Resulting checksum: " + checksum);
            
        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }
}