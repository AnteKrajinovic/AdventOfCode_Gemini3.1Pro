def run_program(register_a, program):
    a = register_a
    b = 0
    c = 0
    ip = 0
    output = []

    while ip < len(program):
        opcode = program[ip]
        operand = program[ip+1]

        # Determine combo operand value
        combo_val = operand
        if operand == 4:
            combo_val = a
        elif operand == 5:
            combo_val = b
        elif operand == 6:
            combo_val = c

        jumped = False

        if opcode == 0:  # adv
            a = a >> combo_val
        elif opcode == 1:  # bxl
            b = b ^ operand
        elif opcode == 2:  # bst
            b = combo_val % 8
        elif opcode == 3:  # jnz
            if a != 0:
                ip = operand
                jumped = True
        elif opcode == 4:  # bxc
            b = b ^ c
        elif opcode == 5:  # out
            output.append(combo_val % 8)
        elif opcode == 6:  # bdv
            b = a >> combo_val
        elif opcode == 7:  # cdv
            c = a >> combo_val

        if not jumped:
            ip += 2

    return output


if __name__ == "__main__":
    program = [2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0]

    # We will build A from the most significant 3 bits to the least significant.
    # At each step, we look for candidates that match the last `length` items of the program.
    valid_A_candidates = [0]

    # Iterate lengths backwards matching the program: 1, 2, 3... up to len(program)
    for length in range(1, len(program) + 1):
        target_output = program[-length:]
        next_valid_A = []

        for current_a in valid_A_candidates:
            # Try all possible 3-bit chunks (0 to 7)
            for d in range(8):
                candidate_a = (current_a << 3) + d

                # Check if this candidate A produces the correct suffix of the program
                result = run_program(candidate_a, program)
                if result == target_output:
                    next_valid_A.append(candidate_a)

        valid_A_candidates = next_valid_A

    # Find the lowest positive initial value for register A
    lowest_a = min(valid_A_candidates)
    print(f"Lowest positive initial value for register A: {lowest_a}")

    # Optional Validation
    print("Verification output:", ",".join(
        map(str, run_program(lowest_a, program))))
