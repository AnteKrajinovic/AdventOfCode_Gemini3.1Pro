def run_program(register_a, register_b, register_c, program):
    a = register_a
    b = register_b
    c = register_c
    ip = 0
    output = []

    def get_combo_val(operand):
        if 0 <= operand <= 3:
            return operand
        elif operand == 4:
            return a
        elif operand == 5:
            return b
        elif operand == 6:
            return c
        else:
            raise ValueError(f"Invalid combo operand: {operand}")

    while ip < len(program):
        opcode = program[ip]
        operand = program[ip+1]

        jumped = False

        if opcode == 0:  # adv
            a = a // (2 ** get_combo_val(operand))
        elif opcode == 1:  # bxl
            b = b ^ operand
        elif opcode == 2:  # bst
            b = get_combo_val(operand) % 8
        elif opcode == 3:  # jnz
            if a != 0:
                ip = operand
                jumped = True
        elif opcode == 4:  # bxc
            b = b ^ c
        elif opcode == 5:  # out
            output.append(str(get_combo_val(operand) % 8))
        elif opcode == 6:  # bdv
            b = a // (2 ** get_combo_val(operand))
        elif opcode == 7:  # cdv
            c = a // (2 ** get_combo_val(operand))

        if not jumped:
            ip += 2

    return ",".join(output)


# Input data
a = 30118712
b = 0
c = 0
program = [2, 4, 1, 3, 7, 5, 4, 2, 0, 3, 1, 5, 5, 5, 3, 0]

result = run_program(a, b, c, program)
print("Output:", result)
