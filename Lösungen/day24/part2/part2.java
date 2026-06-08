import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class part2 {
    
    // Class to represent a logic gate
    static class Gate {
        String input1;
        String operation;
        String input2;
        String output;

        public Gate(String input1, String operation, String input2, String output) {
            this.input1 = input1;
            this.operation = operation;
            this.input2 = input2;
            this.output = output;
        }

        public boolean hasInput(String wire) {
            return input1.equals(wire) || input2.equals(wire);
        }
    }

    public static void main(String[] args) {
        String filePath = "input.txt"; // Make sure the path matches your input file path
        
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            List<Gate> gates = new ArrayList<>();
            
            boolean parsingGates = false;
            
            // Parse input file (skip values section)
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) {
                    parsingGates = true;
                    continue;
                }
                
                if (parsingGates) {
                    String[] parts = line.split(" ");
                    gates.add(new Gate(parts[0], parts[1], parts[2], parts[4]));
                }
            }
            
            // Find the maximum z-wire
            String maxZ = gates.stream()
                .filter(g -> g.output.startsWith("z"))
                .map(g -> g.output)
                .max(String::compareTo)
                .orElse("z45");

            Set<String> swapped = new HashSet<>();

            for (Gate gate : gates) {
                boolean isInputXY = (gate.input1.startsWith("x") || gate.input1.startsWith("y")) 
                                 && (gate.input2.startsWith("x") || gate.input2.startsWith("y"));
                boolean is00 = gate.input1.endsWith("00") && gate.input2.endsWith("00");

                // Rule 1: Output wire starting with 'z' (except the final carry) MUST come from an XOR gate
                if (gate.output.startsWith("z") && !gate.output.equals(maxZ)) {
                    if (!gate.operation.equals("XOR")) {
                        swapped.add(gate.output);
                    }
                }

                // Rule 2: An XOR gate whose output doesn't start with 'z' MUST have x and y as inputs
                if (gate.operation.equals("XOR") && !gate.output.startsWith("z")) {
                    if (!isInputXY) {
                        swapped.add(gate.output);
                    }
                }

                // Rule 3: An XOR gate with x and y inputs (but not x00/y00) must feed into another XOR gate
                if (gate.operation.equals("XOR") && isInputXY && !is00) {
                    boolean feedsXor = gates.stream().anyMatch(g -> g.operation.equals("XOR") && g.hasInput(gate.output));
                    if (!feedsXor) {
                        swapped.add(gate.output);
                    }
                }

                // Rule 4: An AND gate with x and y inputs (but not x00/y00) must feed into an OR gate
                if (gate.operation.equals("AND") && isInputXY && !is00) {
                    boolean feedsOr = gates.stream().anyMatch(g -> g.operation.equals("OR") && g.hasInput(gate.output));
                    if (!feedsOr) {
                        swapped.add(gate.output);
                    }
                }
            }

            // Sort and join the swapped wires
            String result = swapped.stream()
                .sorted()
                .collect(Collectors.joining(","));

            System.out.println("Swapped wires: " + result);

        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }
}