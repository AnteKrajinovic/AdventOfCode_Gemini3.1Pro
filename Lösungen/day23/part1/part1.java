import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class part1 {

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

        Set<Set<String>> triangles = new HashSet<>();
        List<String> nodes = new ArrayList<>(graph.keySet());

        for (int i = 0; i < nodes.size(); i++) {
            String u = nodes.get(i);
            for (int j = i + 1; j < nodes.size(); j++) {
                String v = nodes.get(j);
                if (graph.get(u).contains(v)) {
                    for (int k = j + 1; k < nodes.size(); k++) {
                        String w = nodes.get(k);
                        if (graph.get(u).contains(w) && graph.get(v).contains(w)) {
                            Set<String> triangle = new HashSet<>();
                            triangle.add(u);
                            triangle.add(v);
                            triangle.add(w);
                            triangles.add(triangle);
                        }
                    }
                }
            }
        }

        int count = 0;
        for (Set<String> triangle : triangles) {
            boolean hasT = false;
            for (String node : triangle) {
                if (node.startsWith("t")) {
                    hasT = true;
                    break;
                }
            }
            if (hasT) {
                count++;
            }
        }

        System.out.println("Sets of three inter-connected computers containing at least one computer with a name that starts with t: " + count);
    }
}