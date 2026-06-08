def run_program(A, program):
    """Simulates the 3-bit computer for a given starting value of Register A."""
    output = []
    B = 0
    C = 0
    ip = 0

    while ip < len(program) - 1:
        opcode = program[ip]
        operand = program[ip + 1]

        combo = operand
        if operand == 4:
            combo = A
        elif operand == 5:
            combo = B
        elif operand == 6:
            combo = C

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
            B = B ^ C
        elif opcode == 5:  # out
            output.append(combo % 8)
        elif opcode == 6:  # bdv
            B = A >> combo
        elif opcode == 7:  # cdv
            C = A >> combo

        if not jumped:
            ip += 2

    return output


def find_a(pos, current_a, program):
    """
    Recursive function to backtrack and find the initial value for Register A.
    We reconstruct A in 3-bit chunks from the most significant to least significant bits.
    """
    # Base case: we have matched all positions down to 0!
    if pos < 0:
        return current_a

    # Try all combinations of 3 bits (0 to 7)
    for i in range(8):
        next_a = (current_a << 3) | i

        # Run the simulation with our proposed A value so far
        out = run_program(next_a, program)

        # In Python, we can easily slice the list to compare suffix sequences
        # program[pos:] yields the sub-list from the current index to the end
        if out == program[pos:]:
            # It matches, recurse to find the next 3 bits!
            res = find_a(pos - 1, next_a, program)
            if res != -1:
                # Return this result, since we iterate from 0 to 7, it guarantees the lowest A.
                return res

    return -1  # No path found from this point


def solve():
    program = [2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0]

    # Start finding A recursively.
    # We start matching from the very last instruction of the program.
    result = find_a(len(program) - 1, 0, program)

    if result != -1:
        print(f"Lowest positive initial value for register A: {result}")
    else:
        print("No valid value for register A found.")


if __name__ == "__main__":
    solve()
