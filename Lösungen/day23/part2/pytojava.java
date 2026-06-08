import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class PyToJava {

    // Using a list to pass it by reference and keep track of the largest found clique
    private static List<Set<String>> maxCliqueHolder = new ArrayList<>();

    public static void main(String[] args) {
        Map<String, Set<String>> adj = new HashMap<>();
        Set<String> vertices = new HashSet<>();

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
                    vertices.add(u);
                    vertices.add(v);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
            return;
        }

        // Initialize the max clique
        maxCliqueHolder.add(new HashSet<>());

        // Run the Bron-Kerbosch algorithm
        bronKerbosch(new HashSet<>(), new HashSet<>(vertices), new HashSet<>(), adj);

        // Sort the largest string clique alphabetically
        List<String> largestClique = new ArrayList<>(maxCliqueHolder.get(0));
        Collections.sort(largestClique);
        
        // Join by commas to generate the password
        String password = String.join(",", largestClique);
        System.out.println("The password to get into the LAN party is: " + password);
    }

    private static void bronKerbosch(Set<String> R, Set<String> P, Set<String> X, Map<String, Set<String>> adj) {
        if (P.isEmpty() && X.isEmpty()) {
            if (R.size() > maxCliqueHolder.get(0).size()) {
                maxCliqueHolder.set(0, new HashSet<>(R));
            }
            return;
        }

        // Choose a pivot vertex from P U X to minimize recursive branching
        Set<String> pUnionX = new HashSet<>(P);
        pUnionX.addAll(X);
        String pivot = pUnionX.iterator().next();

        // Get neighbors of the pivot
        Set<String> pivotAdj = adj.getOrDefault(pivot, Collections.emptySet());
        
        // We only need to iterate over nodes in P \ adj(pivot)
        Set<String> pDiffAdjPivot = new HashSet<>(P);
        pDiffAdjPivot.removeAll(pivotAdj);

        for (String v : pDiffAdjPivot) {
            Set<String> newR = new HashSet<>(R);
            newR.add(v);

            Set<String> vAdj = adj.getOrDefault(v, Collections.emptySet());

            Set<String> newP = new HashSet<>(P);
            newP.retainAll(vAdj); // P intersect adj(v)

            Set<String> newX = new HashSet<>(X);
            newX.retainAll(vAdj); // X intersect adj(v)

            bronKerbosch(newR, newP, newX, adj);

            P.remove(v);
            X.add(v);
        }
    }
}