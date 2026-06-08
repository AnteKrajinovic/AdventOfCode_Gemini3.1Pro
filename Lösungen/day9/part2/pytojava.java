import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class pytojava {

    public static void main(String[] args) {
        try {
            // Read input.txt from the same directory
            String inputString = Files.readString(Path.of("input.txt")).trim();

            Map<Integer, int[]> files = new HashMap<>(); // Stores int[]{position, length}
            List<int[]> freeSpaces = new ArrayList<>();  // Stores int[]{position, length}

            int pos = 0;
            int fileId = 0;

            // Parse the input to get file locations and free space locations
            for (int i = 0; i < inputString.length(); i++) {
                int length = inputString.charAt(i) - '0';

                if (i % 2 == 0) { // File
                    if (length > 0) {
                        files.put(fileId, new int[]{pos, length});
                    }
                    fileId++;
                    pos += length;
                } else { // Free space
                    if (length > 0) {
                        freeSpaces.add(new int[]{pos, length});
                    }
                    pos += length;
                }
            }

            int maxFileId = fileId - 1;

            // Process files in decreasing order of file ID
            for (int fid = maxFileId; fid >= 0; fid--) {
                if (!files.containsKey(fid)) {
                    continue;
                }

                int[] fileData = files.get(fid);
                int filePos = fileData[0];
                int fileLength = fileData[1];

                int bestSpaceIdx = -1;
                // Find the first suitable free space to the left of the file
                for (int idx = 0; idx < freeSpaces.size(); idx++) {
                    int[] space = freeSpaces.get(idx);
                    
                    if (space[0] >= filePos) {
                        break; // We can only move files to the left
                    }
                    if (space[1] >= fileLength) {
                        bestSpaceIdx = idx;
                        break;
                    }
                }

                // If a suitable space is found, move the file
                if (bestSpaceIdx != -1) {
                    int[] space = freeSpaces.get(bestSpaceIdx);

                    // Update the file's position
                    fileData[0] = space[0];

                    // Update the free space's position and remaining length
                    space[0] += fileLength;
                    space[1] -= fileLength;
                }
            }

            // Calculate the checksum
            long checksum = 0;
            for (Map.Entry<Integer, int[]> entry : files.entrySet()) {
                long fid = entry.getKey();
                int startPos = entry.getValue()[0];
                int length = entry.getValue()[1];

                for (int i = 0; i < length; i++) {
                    checksum += fid * (startPos + i);
                }
            }

            System.out.println("Filesystem checksum: " + checksum);

        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }
}