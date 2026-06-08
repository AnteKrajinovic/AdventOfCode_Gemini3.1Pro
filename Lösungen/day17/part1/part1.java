import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class part1 {

    public static void main(String[] args) {
        // Initial register values
        long A = 30118712;
        long B = 0;
        long C = 0;
        
        // The program
        int[] program = {2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0};
        
        int ip = 0; // instruction pointer
        List<Long> output = new ArrayList<>();
        
        while (ip < program.length - 1) { // safely ensure we can read opcode and operand
            int opcode = program[ip];
            int operand = program[ip + 1];
            
            // Calculate combo operand
            long combo = operand;
            if (operand == 4) {
                combo = A;
            } else if (operand == 5) {
                combo = B;
            } else if (operand == 6) {
                combo = C;
            }
            // operand 7 is reserved and will not appear in valid programs
            
            boolean jumped = false;
            
            switch (opcode) {
                case 0: // adv
                    // Divide A by 2^combo. Right bit-shift is equivalent to division by powers of 2 for positive numbers.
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
                    output.add(combo % 8);
                    break;
                case 6: // bdv
                    B = A >> combo;
                    break;
                case 7: // cdv
                    C = A >> combo;
                    break;
                default:
                    throw new IllegalArgumentException("Unknown opcode: " + opcode);
            }
            
            // Instruction pointer increases by 2 unless a jump occurred
            if (!jumped) {
                ip += 2;
            }
        }
        
        // Join the output values with commas
        String result = output.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
                
        System.out.println("Output: " + result);
    }
}