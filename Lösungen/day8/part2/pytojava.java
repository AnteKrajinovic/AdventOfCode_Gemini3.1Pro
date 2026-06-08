import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class pytojava {
    
    // A simple record to store grid coordinates
    record Point(int r, int c) {}

    public static void main(String[] args) {
        try {
            // Read all lines from input.txt
            List<String> lines = Files.readAllLines(Path.of("input.txt"));
            
            // Remove any trailing empty lines
            while (!lines.isEmpty() && lines.get(lines.size() - 1).trim().isEmpty()) {
                lines.remove(lines.size() - 1);
            }
            
            int result = solveDay8Part2(lines);
            System.out.println("Total unique antinode locations (Part 2): " + result);
            
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    public static int solveDay8Part2(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return 0;
        }

        int rows = lines.size();
        int cols = lines.get(0).length();

        // Locate all antennas, grouped by frequency
        Map<Character, List<Point>> antennas = new HashMap<>();
        for (int r = 0; r < rows; r++) {
            String line = lines.get(r);
            for (int c = 0; c < cols; c++) {
                char ch = line.charAt(c);
                if (ch != '.') {
                    antennas.computeIfAbsent(ch, k -> new ArrayList<>()).add(new Point(r, c));
                }
            }
        }

        // Use a set to store unique antinode coordinates
        Set<Point> uniqueAntinodes = new HashSet<>();

        // Process each frequency group
        for (List<Point> coords : antennas.values()) {
            int n = coords.size();
            
            if (n < 2) {
                continue;
            }
            
            // Compare every pair of antennas in this frequency group
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    Point p1 = coords.get(i);
                    Point p2 = coords.get(j);

                    // Calculate the distance vector between the pair
                    int dr = p2.r() - p1.r();
                    int dc = p2.c() - p1.c();

                    // Simplify the vector using Greatest Common Divisor (GCD)
                    int g = gcd(Math.abs(dr), Math.abs(dc));
                    int drStep = dr / g;
                    int dcStep = dc / g;

                    // Trace forwards along the line from the first antenna
                    int currR = p1.r();
                    int currC = p1.c();
                    while (currR >= 0 && currR < rows && currC >= 0 && currC < cols) {
                        uniqueAntinodes.add(new Point(currR, currC));
                        currR += drStep;
                        currC += dcStep;
                    }

                    // Trace backwards along the line from the first antenna
                    currR = p1.r();
                    currC = p1.c();
                    while (currR >= 0 && currR < rows && currC >= 0 && currC < cols) {
                        uniqueAntinodes.add(new Point(currR, currC));
                        currR -= drStep;
                        currC -= dcStep;
                    }
                }
            }
        }

        return uniqueAntinodes.size();
    }

    // Helper method to compute the Greatest Common Divisor (Euclidean algorithm)
    private static int gcd(int a, int b) {
        if (b == 0) {
            return a;
        }
        return gcd(b, a % b);
    }
}