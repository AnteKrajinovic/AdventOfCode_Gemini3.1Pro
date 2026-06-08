import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class part1 {
    public static void main(String[] args) {
        String filePath = "input.txt";
        
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            long totalTokens = 0;
            
            Pattern buttonAPattern = Pattern.compile("Button A: X\\+(\\d+), Y\\+(\\d+)");
            Pattern buttonBPattern = Pattern.compile("Button B: X\\+(\\d+), Y\\+(\\d+)");
            Pattern prizePattern = Pattern.compile("Prize: X=(\\d+), Y=(\\d+)");
            
            long ax = 0, ay = 0, bx = 0, by = 0, px = 0, py = 0;
            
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
                    px = Long.parseLong(mp.group(1));
                    py = Long.parseLong(mp.group(2));
                    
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
                            if (a >= 0 && a <= 100 && b >= 0 && b <= 100) {
                                totalTokens += a * 3 + b * 1;
                            }
                        }
                    } else {
                        // If determinant is 0, we'd have to handle collinear cases,
                        // but usually advent of code inputs have a unique solution or no solution.
                    }
                }
            }
            System.out.println("Fewest tokens to win all possible prizes: " + totalTokens);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}