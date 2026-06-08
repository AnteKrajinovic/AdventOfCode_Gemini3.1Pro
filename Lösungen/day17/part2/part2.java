import java.util.ArrayList;
import java.util.List;

public class part2 {

    public static void main(String[] args) {
        int[] program = {2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0};
        
        // Start finding A recursively.
        // We start matching from the very last instruction of the program.
        long result = findA(program.length - 1, 0, program);
        
        if (result != -1) {
            System.out.println("Lowest positive initial value for register A: " + result);
        } else {
            System.out.println("No valid value for register A found.");
        }
    }

    /**
     * Recursive function to backtrack and find the initial value for Register A.
     * We reconstruct A in 3-bit chunks from the most significant to least significant bits.
     */
    private static long findA(int pos, long currentA, int[] program) {
        // Base case: we have matched all positions down to 0!
        if (pos < 0) {
            return currentA;
        }
        
        // Try all combinations of 3 bits (0 to 7)
        for (int i = 0; i < 8; i++) {
            long nextA = (currentA << 3) | i;
            
            // Run the simulation with our proposed A value so far
            List<Integer> out = runProgram(nextA, program);
            
            // Expected length of output for 'nextA' is the number of elements from 'pos' to the end.
            int expectedLength = program.length - pos;
            
            if (out.size() == expectedLength) {
                // Verify the sequence matches the end of the required program exactly.
                boolean match = true;
                for (int j = 0; j < out.size(); j++) {
                    if (out.get(j) != program[pos + j]) {
                        match = false;
                        break;
                    }
                }
                
                if (match) {
                    // It matches, recurse to find the next 3 bits!
                    long res = findA(pos - 1, nextA, program);
                    if (res != -1) {
                        return res; // Return this result, since we iterate from 0 to 7, it guarantees the lowest A.
                    }
                }
            }
        }
        
        return -1; // No path found from this point
    }

    /**
     * Helper to simulate the 3-bit computer for a given starting value of Register A.
     */
    private static List<Integer> runProgram(long A, int[] program) {
        List<Integer> output = new ArrayList<>();
        long B = 0;
        long C = 0;
        int ip = 0;
        
        while (ip < program.length - 1) {
            int opcode = program[ip];
            int operand = program[ip + 1];
            
            long combo = operand;
            if (operand == 4) combo = A;
            else if (operand == 5) combo = B;
            else if (operand == 6) combo = C;
            
            boolean jumped = false;
            
            switch (opcode) {
                case 0: // adv
                    A = A >> combo;
                    break;
                case 1: // bxl
                    B = B ^ operand;
                    break;
                case 2: // bst
                    B = combo % 8;
                    break;
                case 3: // jnz
                    if (A != 0) {
                        ip = operand;
                        jumped = true;
                    }
                    break;
                case 4: // bxc
                    B = B ^ C;
                    break;
                case 5: // out
                    output.add((int) (combo % 8));
                    break;
                case 6: // bdv
                    B = A >> combo;
                    break;
                case 7: // cdv
                    C = A >> combo;
                    break;
            }
            
            if (!jumped) {
                ip += 2;
            }
        }
        return output;
    }
}