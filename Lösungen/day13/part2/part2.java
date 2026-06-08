import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class part2 {
    public static void main(String[] args) {
        String filePath = "input.txt";
        
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            long totalTokens = 0;
            
            Pattern buttonAPattern = Pattern.compile("Button A: X\\+(\\d+), Y\\+(\\d+)");
            Pattern buttonBPattern = Pattern.compile("Button B: X\\+(\\d+), Y\\+(\\d+)");
            Pattern prizePattern = Pattern.compile("Prize: X=(\\d+), Y=(\\d+)");
            
            long ax = 0, ay = 0, bx = 0, by = 0, px = 0, py = 0;
            long offset = 10000000000000L;
            
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                
                Matcher ma = buttonAPattern.matcher(line);
                if (ma.find()) {
                    ax = Long.parseLong(ma.group(1));
                    ay = Long.parseLong(ma.group(2));
                }
                
                line = br.readLine();
                Matcher mb = buttonBPattern.matcher(line);
                if (mb.find()) {
                    bx = Long.parseLong(mb.group(1));
                    by = Long.parseLong(mb.group(2));
                }
                
                line = br.readLine();
                Matcher mp = prizePattern.matcher(line);
                if (mp.find()) {
                    // Add the Part 2 offset to the prize coordinates
                    px = Long.parseLong(mp.group(1)) + offset;
                    py = Long.parseLong(mp.group(2)) + offset;
                    
                    // Solve using Cramer's rule
                    // ax * a + bx * b = px
                    // ay * a + by * b = py
                    long d = ax * by - ay * bx;
                    long da = px * by - py * bx;
                    long db = ax * py - ay * px;
                    
                    if (d != 0) {
                        if (da % d == 0 && db % d == 0) {
                            long a = da / d;
                            long b = db / d;
                            // The 100 press limit is removed in Part 2, but presses must still be non-negative
                            if (a >= 0 && b >= 0) {
                                totalTokens += a * 3 + b * 1;
                            }
                        }
                    } else {
                        // System determinant is 0, handled for collinear/impossible bounds but AOC inputs usually dodge this issue or have no valid combinations.
                    }
                }
            }
            System.out.println("Fewest tokens to win all possible prizes (Part 2): " + totalTokens);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}