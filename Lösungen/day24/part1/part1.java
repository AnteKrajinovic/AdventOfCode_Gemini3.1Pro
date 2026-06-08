import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class part1 {
    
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
    }

    public static void main(String[] args) {
        String filePath = "input.txt"; // Make sure the path matches your input file path
        
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            
            Map<String, Integer> wireValues = new HashMap<>();
            List<Gate> gates = new ArrayList<>();
            
            boolean parsingGates = false;
            
            // Parse input file
            for (String line : lines) {
                line = line.trim();
                
                if (line.isEmpty()) {
                    parsingGates = true;
                    continue;
                }
                
                if (!parsingGates) {
                    // Parse initial wire values (e.g., "x00: 1")
                    String[] parts = line.split(": ");
                    wireValues.put(parts[0], Integer.parseInt(parts[1]));
                } else {
                    // Parse gate logic (e.g., "x00 AND y00 -> z00")
                    String[] parts = line.split(" ");
                    // parts[0] = input1, parts[1] = operation, parts[2] = input2, parts[3] = "->", parts[4] = output
                    gates.add(new Gate(parts[0], parts[1], parts[2], parts[4]));
                }
            }
            
            // Simulate gates
            boolean changed = true;
            while (changed) {
                changed = false;
                
                for (Gate gate : gates) {
                    // If the output is not yet calculated, and both inputs are available
                    if (!wireValues.containsKey(gate.output) 
                            && wireValues.containsKey(gate.input1) 
                            && wireValues.containsKey(gate.input2)) {
                        
                        int val1 = wireValues.get(gate.input1);
                        int val2 = wireValues.get(gate.input2);
                        int result = 0;
                        
                        // Execute gate operation
                        switch (gate.operation) {
                            case "AND":
                                result = val1 & val2;
                                break;
                            case "OR":
                                result = val1 | val2;
                                break;
                            case "XOR":
                                result = val1 ^ val2;
                                break;
                        }
                        
                        wireValues.put(gate.output, result);
                        changed = true; // Mark as changed, so simulation continues
                    }
                }
            }
            
            // Extract the 'z' wires and sort them descending (z12, z11, ..., z00)
            List<String> zWires = new ArrayList<>();
            for (String wire : wireValues.keySet()) {
                if (wire.startsWith("z")) {
                    zWires.add(wire);
                }
            }
            zWires.sort((a, b) -> b.compareTo(a));
            
            // Form the binary string and convert it to a decimal number
            long decimalResult = 0;
            for (String zWire : zWires) {
                int bit = wireValues.get(zWire);
                decimalResult = (decimalResult << 1) | bit;
            }
            
            System.out.println("Output on the wires starting with z: " + decimalResult);
            
        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }
}