import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class pytojava {

    public static void main(String[] args) {
        try {
            // Read input.txt from the same directory
            String inputString = Files.readString(Path.of("input.txt")).trim();

            // Parse the disk map
            List<Integer> disk = new ArrayList<>();
            int fileId = 0;
            boolean isFile = true;

            for (char c : inputString.toCharArray()) {
                int length = c - '0'; // Convert char to int
                for (int i = 0; i < length; i++) {
                    if (isFile) {
                        disk.add(fileId);
                    } else {
                        disk.add(-1); // Use -1 to represent '.' (free space)
                    }
                }
                if (isFile) {
                    fileId++;
                }
                isFile = !isFile;
            }

            // Compact the disk
            int left = 0;
            int right = disk.size() - 1;

            while (true) {
                // Find the next free space block from the left
                while (left < disk.size() && disk.get(left) != -1) {
                    left++;
                }

                // Find the next file block from the right
                while (right >= 0 && disk.get(right) == -1) {
                    right--;
                }

                // Stop if there are no more gaps remaining between file blocks
                if (left >= right) {
                    break;
                }

                // Move the file block to the free space
                disk.set(left, disk.get(right));
                disk.set(right, -1);
                
                left++;
                right--;
            }

            // Calculate the checksum
            long checksum = 0; // Use long to prevent overflow
            for (int pos = 0; pos < disk.size(); pos++) {
                int val = disk.get(pos);
                if (val != -1) {
                    checksum += (long) pos * val;
                }
            }

            System.out.println("Filesystem checksum: " + checksum);

        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }
}