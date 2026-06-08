import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class pytojava {

    public static List<Integer> runProgram(long registerA, int[] program) {
        long a = registerA;
        long b = 0;
        long c = 0;
        int ip = 0;
        List<Integer> output = new ArrayList<>();

        while (ip < program.length) {
            int opcode = program[ip];
            int operand = program[ip + 1];

            // Determine combo operand value
            long comboVal = operand;
            if (operand == 4) {
                comboVal = a;
            } else if (operand == 5) {
                comboVal = b;
            } else if (operand == 6) {
                comboVal = c;
            }

            boolean jumped = false;

            switch (opcode) {
                case 0: // adv
                    a = a >> comboVal;
                    break;
                case 1: // bxl
                    b = b ^ operand;
                    break;
                case 2: // bst
                    b = comboVal % 8;
                    break;
                case 3: // jnz
                    if (a != 0) {
                        ip = operand;
                        jumped = true;
                    }
                    break;
                case 4: // bxc
                    b = b ^ c;
                    break;
                case 5: // out
                    output.add((int) (comboVal % 8));
                    break;
                case 6: // bdv
                    b = a >> comboVal;
                    break;
                case 7: // cdv
                    c = a >> comboVal;
                    break;
            }

            if (!jumped) {
                ip += 2;
            }
        }

        return output;
    }

    public static void main(String[] args) {
        int[] program = {2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0};

        // We will build A from the most significant 3 bits to the least significant.
        // At each step, we look for candidates that match the last `length` items of the program.
        List<Long> validACandidates = new ArrayList<>();
        validACandidates.add(0L);

        // Iterate lengths backwards matching the program: 1, 2, 3... up to program.length
        for (int length = 1; length <= program.length; length++) {
            
            // Build the target output which is the last 'length' elements of the program
            List<Integer> targetOutput = new ArrayList<>();
            for (int i = program.length - length; i < program.length; i++) {
                targetOutput.add(program[i]);
            }

            List<Long> nextValidA = new ArrayList<>();

            for (long currentA : validACandidates) {
                // Try all possible 3-bit chunks (0 to 7)
                for (int d = 0; d < 8; d++) {
                    long candidateA = (currentA << 3) + d;

                    // Check if this candidate A produces the correct suffix of the program
                    List<Integer> result = runProgram(candidateA, program);
                    if (result.equals(targetOutput)) {
                        nextValidA.add(candidateA);
                    }
                }
            }
            validACandidates = nextValidA;
        }

        // Find the lowest positive initial value for register A
        long lowestA = Collections.min(validACandidates);
        System.out.println("Lowest positive initial value for register A: " + lowestA);

        // Optional Validation
        List<Integer> verificationOutput = runProgram(lowestA, program);
        System.out.println("Verification output: " + verificationOutput.toString().replaceAll("[\\[\\] ]", ""));
    }
}