import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class pytojava {
    public static void main(String[] args) {
        try {
            // Read the input directly from "input.txt"
            String content = Files.readString(Path.of("input.txt"));
            
            // Split the input into blocks, handling both Windows and Linux line endings
            String[] blocks = content.trim().split("\\r?\\n\\r?\\n");
            
            Pattern patternA = Pattern.compile("Button A: X\\+(\\d+), Y\\+(\\d+)");
            Pattern patternB = Pattern.compile("Button B: X\\+(\\d+), Y\\+(\\d+)");
            Pattern patternPrize = Pattern.compile("Prize: X=(\\d+), Y=(\\d+)");
            
            long totalTokens = 0;
            // The massive offset for part 2
            long offset = 10000000000000L;
            
            for (String block : blocks) {
                String[] lines = block.split("\\r?\\n");
                
                if (lines.length < 3) continue;
                
                Matcher matchA = patternA.matcher(lines[0]);
                Matcher matchB = patternB.matcher(lines[1]);
                Matcher matchPrize = patternPrize.matcher(lines[2]);
                
                if (matchA.find() && matchB.find() && matchPrize.find()) {
                    long ax = Long.parseLong(matchA.group(1));
                    long ay = Long.parseLong(matchA.group(2));
                    long bx = Long.parseLong(matchB.group(1));
                    long by = Long.parseLong(matchB.group(2));
                    long px = Long.parseLong(matchPrize.group(1)) + offset;
                    long py = Long.parseLong(matchPrize.group(2)) + offset;
                    
                    // Solving the linear equations:
                    // a * ax + b * bx = px
                    // a * ay + b * by = py
                    long determinant = ax * by - ay * bx;
                    
                    if (determinant != 0) {
                        long aNumerator = px * by - py * bx;
                        
                        // Check if 'a' is an integer
                        if (aNumerator % determinant == 0) {
                            long a = aNumerator / determinant;
                            
                            long bNumerator = px - a * ax;
                            
                            // Check if 'b' is an integer
                            if (bNumerator % bx == 0) {
                                long b = bNumerator / bx;
                                
                                // Ensure presses are positive
                                if (a >= 0 && b >= 0) {
                                    totalTokens += a * 3 + b * 1;
                                }
                            }
                        }
                    }
                }
            }
            
            System.out.println("Fewest tokens to win all possible prizes: " + totalTokens);
            
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }
}