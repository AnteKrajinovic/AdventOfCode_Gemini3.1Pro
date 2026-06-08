import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class part2 {

    static Set<String> maxClique = new HashSet<>();

    public static void main(String[] args) {
        String filePath = "input.txt";
        Map<String, Set<String>> graph = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("-");
                String u = parts[0];
                String v = parts[1];

                graph.putIfAbsent(u, new HashSet<>());
                graph.putIfAbsent(v, new HashSet<>());
                graph.get(u).add(v);
                graph.get(v).add(u);
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }

        Set<String> R = new HashSet<>();
        Set<String> P = new HashSet<>(graph.keySet());
        Set<String> X = new HashSet<>();

        // Use Bron-Kerbosch algorithm to find all maximal cliques
        bronKerbosch(R, P, X, graph);

        // Sort alphabetically
        List<String> sortedClique = new ArrayList<>(maxClique);
        Collections.sort(sortedClique);
        
        // Join with commas
        String password = String.join(",", sortedClique);

        System.out.println("Password to get into the LAN party: " + password);
    }

    static void bronKerbosch(Set<String> R, Set<String> P, Set<String> X, Map<String, Set<String>> graph) {
        if (P.isEmpty() && X.isEmpty()) {
            if (R.size() > maxClique.size()) {
                maxClique = new HashSet<>(R);
            }
            return;
        }

        // Choosing a pivot to optimize the search recursively
        String pivot = getPivot(P, X, graph);
        Set<String> P_without_N_pivot = new HashSet<>(P);
        if (pivot != null) {
            P_without_N_pivot.removeAll(graph.get(pivot));
        }

        for (String v : P_without_N_pivot) {
            Set<String> nextR = new HashSet<>(R);
            nextR.add(v);

            Set<String> nextP = new HashSet<>(P);
            nextP.retainAll(graph.get(v));

            Set<String> nextX = new HashSet<>(X);
            nextX.retainAll(graph.get(v));

            bronKerbosch(nextR, nextP, nextX, graph);

            P.remove(v);
            X.add(v);
        }
    }

    static String getPivot(Set<String> P, Set<String> X, Map<String, Set<String>> graph) {
        String bestPivot = null;
        int maxDegree = -1;
        Set<String> candidates = new HashSet<>(P);
        candidates.addAll(X);
        
        for (String v : candidates) {
            Set<String> intersection = new HashSet<>(P);
            intersection.retainAll(graph.get(v));
            if (intersection.size() > maxDegree) {
                maxDegree = intersection.size();
                bestPivot = v;
            }
        }
        return bestPivot;
    }
}