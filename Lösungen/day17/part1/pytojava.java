import java.util.ArrayList;
import java.util.List;

public class pytojava {

    public static String runProgram(long registerA, long registerB, long registerC, int[] program) {
        long a = registerA;
        long b = registerB;
        long c = registerC;
        int ip = 0;
        List<String> output = new ArrayList<>();

        while (ip < program.length) {
            int opcode = program[ip];
            int operand = program[ip + 1];
            boolean jumped = false;

            // Determine combo operand value
            long comboVal = -1;
            if (operand >= 0 && operand <= 3) {
                comboVal = operand;
            } else if (operand == 4) {
                comboVal = a;
            } else if (operand == 5) {
                comboVal = b;
            } else if (operand == 6) {
                comboVal = c;
            } else {
                throw new IllegalArgumentException("Invalid combo operand: " + operand);
            }

            // Execute instruction
            switch (opcode) {
                case 0: // adv
                    a = a / (long) Math.pow(2, comboVal);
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
                    output.add(String.valueOf(comboVal % 8));
                    break;
                case 6: // bdv
                    b = a / (long) Math.pow(2, comboVal);
                    break;
                case 7: // cdv
                    c = a / (long) Math.pow(2, comboVal);
                    break;
            }

            if (!jumped) {
                ip += 2;
            }
        }

        return String.join(",", output);
    }

    public static void main(String[] args) {
        long a = 30118712;
        long b = 0;
        long c = 0;
        int[] program = {2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0};

        String result = runProgram(a, b, c, program);
        System.out.println("Output: " + result);
    }
}