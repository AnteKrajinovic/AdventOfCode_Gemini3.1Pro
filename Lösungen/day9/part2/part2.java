import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class part2 {
    
    static class FileBlock {
        int id;
        int pos;
        int len;
        
        FileBlock(int id, int pos, int len) {
            this.id = id;
            this.pos = pos;
            this.len = len;
        }
    }
    
    static class SpaceBlock {
        int pos;
        int len;
        
        SpaceBlock(int pos, int len) {
            this.pos = pos;
            this.len = len;
        }
    }

    public static void main(String[] args) {
        String inputFile = "input.txt"; // Make sure your input file is named input.txt

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line = br.readLine();
            if (line == null || line.trim().isEmpty()) {
                return;
            }
            
            line = line.trim();

            List<FileBlock> files = new ArrayList<>();
            List<SpaceBlock> spaces = new ArrayList<>();
            
            // Step 1: Parse the disk map into explicit files and spaces
            int pos = 0;
            int fileId = 0;
            
            for (int i = 0; i < line.length(); i++) {
                int len = line.charAt(i) - '0';
                if (i % 2 == 0) {
                    files.add(new FileBlock(fileId, pos, len));
                    fileId++;
                } else {
                    if (len > 0) {
                        spaces.add(new SpaceBlock(pos, len));
                    }
                }
                pos += len;
            }
            
            // Step 2: Compact the disk by moving whole files
            // Process files in decreasing order of ID
            for (int i = files.size() - 1; i >= 0; i--) {
                FileBlock f = files.get(i);
                
                // Find leftmost space that is to the left of the file and large enough
                for (int j = 0; j < spaces.size(); j++) {
                    SpaceBlock s = spaces.get(j);
                    
                    if (s.pos >= f.pos) {
                        // Space is to the right of the file, no need to keep searching
                        break; 
                    }
                    
                    if (s.len >= f.len) {
                        // Move the file
                        f.pos = s.pos;
                        
                        // Update the available space
                        s.pos += f.len;
                        s.len -= f.len;
                        
                        // Optional optimization: remove fully consumed spaces
                        if (s.len == 0) {
                            spaces.remove(j);
                        }
                        
                        break; // Stop looking for a space for this file
                    }
                }
            }
            
            // Step 3: Calculate the resulting checksum
            long checksum = 0;
            for (FileBlock f : files) {
                // Sum positions to calculate checksum for this file
                for (int k = 0; k < f.len; k++) {
                    checksum += (long) (f.pos + k) * f.id;
                }
            }
            
            System.out.println("Resulting checksum: " + checksum);
            
        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }
}