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
            
            for (String block : blocks) {
                String[] lines = block.split("\\r?\\n");
                
                Matcher matchA = patternA.matcher(lines[0]);
                Matcher matchB = patternB.matcher(lines[1]);
                Matcher matchPrize = patternPrize.matcher(lines[2]);
                
                if (matchA.find() && matchB.find() && matchPrize.find()) {
                    long ax = Long.parseLong(matchA.group(1));
                    long ay = Long.parseLong(matchA.group(2));
                    long bx = Long.parseLong(matchB.group(1));
                    long by = Long.parseLong(matchB.group(2));
                    long px = Long.parseLong(matchPrize.group(1));
                    long py = Long.parseLong(matchPrize.group(2));
                    
                    long minTokens = Long.MAX_VALUE;
                    
                    // Try all combinations of button A and B presses up to 100
                    for (long a = 0; a <= 100; a++) {
                        for (long b = 0; b <= 100; b++) {
                            // Check if the claw exactly aligns with the prize
                            if (a * ax + b * bx == px && a * ay + b * by == py) {
                                long tokens = a * 3 + b * 1;
                                if (tokens < minTokens) {
                                    minTokens = tokens;
                                }
                            }
                        }
                    }
                    
                    // If we successfully found a valid combination, add it to our total
                    if (minTokens != Long.MAX_VALUE) {
                        totalTokens += minTokens;
                    }
                }
            }
            
            System.out.println("Fewest tokens to win all possible prizes: " + totalTokens);
            
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }
}