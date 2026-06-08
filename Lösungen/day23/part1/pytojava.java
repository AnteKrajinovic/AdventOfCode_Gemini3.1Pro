import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class PyToJava {
    public static void main(String[] args) {
        Map<String, Set<String>> adj = new HashMap<>();

        // Read the input from a file named input.txt
        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                
                String[] parts = line.split("-");
                if (parts.length == 2) {
                    String u = parts[0];
                    String v = parts[1];
                    
                    adj.computeIfAbsent(u, k -> new HashSet<>()).add(v);
                    adj.computeIfAbsent(v, k -> new HashSet<>()).add(u);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
            return;
        }

        // Store triangles as sorted lists inside a Set to prevent duplicates
        Set<List<String>> triangles = new HashSet<>();

        // Find all sets of 3 inter-connected computers
        for (String u : adj.keySet()) {
            for (String v : adj.get(u)) {
                for (String w : adj.get(v)) {
                    // Check if it forms a triangle/3-clique
                    if (adj.get(w).contains(u)) {
                        List<String> triangle = Arrays.asList(u, v, w);
                        Collections.sort(triangle); // Sort to ensure uniqueness in the Set
                        triangles.add(triangle);
                    }
                }
            }
        }

        // Count how many contain at least one computer starting with 't'
        int count = 0;
        for (List<String> triangle : triangles) {
            for (String computer : triangle) {
                if (computer.startsWith("t")) {
                    count++;
                    break; // Break early if we found one starting with 't'
                }
            }
        }

        System.out.println("Number of sets with at least one 't' computer: " + count);
    }
}