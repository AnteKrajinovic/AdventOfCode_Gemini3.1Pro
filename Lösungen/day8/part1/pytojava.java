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
            
            // Remove any trailing empty lines (acting like string.strip() in Python)
            while (!lines.isEmpty() && lines.get(lines.size() - 1).trim().isEmpty()) {
                lines.remove(lines.size() - 1);
            }
            
            int result = solveDay8Part1(lines);
            System.out.println("Total unique antinode locations: " + result);
            
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    public static int solveDay8Part1(List<String> lines) {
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
                    // computeIfAbsent is similar to Python's dictionary initialization
                    antennas.computeIfAbsent(ch, k -> new ArrayList<>()).add(new Point(r, c));
                }
            }
        }

        // Use a set to store unique antinode coordinates
        Set<Point> uniqueAntinodes = new HashSet<>();

        // Process each frequency group
        for (List<Point> coords : antennas.values()) {
            int n = coords.size();
            
            // Compare every pair of antennas in this frequency group
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    Point p1 = coords.get(i);
                    Point p2 = coords.get(j);

                    // Calculate the distance vector between the pair
                    int dr = p2.r() - p1.r();
                    int dc = p2.c() - p1.c();

                    // Antinode 1 (on the far side of antenna 1)
                    int ar1 = p1.r() - dr;
                    int ac1 = p1.c() - dc;

                    // Antinode 2 (on the far side of antenna 2)
                    int ar2 = p2.r() + dr;
                    int ac2 = p2.c() + dc;

                    // Check if antinodes are within grid bounds
                    if (ar1 >= 0 && ar1 < rows && ac1 >= 0 && ac1 < cols) {
                        uniqueAntinodes.add(new Point(ar1, ac1));
                    }
                    if (ar2 >= 0 && ar2 < rows && ac2 >= 0 && ac2 < cols) {
                        uniqueAntinodes.add(new Point(ar2, ac2));
                    }
                }
            }
        }

        return uniqueAntinodes.size();
    }
}