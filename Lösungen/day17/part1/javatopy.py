def solve():
    # Initial register values
    A = 30118712
    B = 0
    C = 0

    # The program
    program = [2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0]

    ip = 0  # instruction pointer
    output = []

    while ip < len(program) - 1:
        opcode = program[ip]
        operand = program[ip + 1]

        # Calculate combo operand
        combo = operand
        if operand == 4:
            combo = A
        elif operand == 5:
            combo = B
        elif operand == 6:
            combo = C
        # operand 7 is reserved

        jumped = False

        if opcode == 0:    # adv
            A = A >> combo
        elif opcode == 1:  # bxl
            B = B ^ operand
        elif opcode == 2:  # bst
            B = combo % 8
        elif opcode == 3:  # jnz
            if A != 0:
                ip = operand
                jumped = True
        elif opcode == 4:  # bxc
            # For legacy reasons, bxc reads an operand but ignores it.
            B = B ^ C
        elif opcode == 5:  # out
            output.append(combo % 8)
        elif opcode == 6:  # bdv
            B = A >> combo
        elif opcode == 7:  # cdv
            C = A >> combo
        else:
            raise ValueError(f"Unknown opcode: {opcode}")

        # Instruction pointer increases by 2 unless a jump occurred
        if not jumped:
            ip += 2

    # Join the output values with commas
    result = ",".join(map(str, output))
    print(f"Output: {result}")


if __name__ == "__main__":
    solve()
