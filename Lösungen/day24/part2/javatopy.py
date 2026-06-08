import sys


def main():
    file_path = "input.txt"  # Make sure the path matches your input file path

    try:
        with open(file_path, 'r') as f:
            lines = f.read().splitlines()

        gates = []
        parsing_gates = False

        # Parse input file (skip values section)
        for line in lines:
            line = line.strip()
            if not line:
                parsing_gates = True
                continue

            if parsing_gates:
                # parts[0] = input1, parts[1] = operation, parts[2] = input2, parts[3] = "->", parts[4] = output
                parts = line.split(" ")
                gates.append({
                    'input1': parts[0],
                    'operation': parts[1],
                    'input2': parts[2],
                    'output': parts[4]
                })

        # Find the maximum z-wire
        z_wires = [gate['output']
                   for gate in gates if gate['output'].startswith('z')]
        max_z = max(z_wires) if z_wires else "z45"

        swapped = set()

        def has_input(g, wire):
            return g['input1'] == wire or g['input2'] == wire

        for gate in gates:
            input1 = gate['input1']
            input2 = gate['input2']
            output = gate['output']
            op = gate['operation']

            is_input_xy = (input1.startswith('x') or input1.startswith('y')) and \
                          (input2.startswith('x') or input2.startswith('y'))
            is_00 = input1.endswith('00') and input2.endswith('00')

            # Rule 1: Output wire starting with 'z' (except the final carry) MUST come from an XOR gate
            if output.startswith('z') and output != max_z:
                if op != 'XOR':
                    swapped.add(output)

            # Rule 2: An XOR gate whose output doesn't start with 'z' MUST have x and y as inputs
            if op == 'XOR' and not output.startswith('z'):
                if not is_input_xy:
                    swapped.add(output)

            # Rule 3: An XOR gate with x and y inputs (but not x00/y00) must feed into another XOR gate
            if op == 'XOR' and is_input_xy and not is_00:
                feeds_xor = any(g['operation'] == 'XOR' and has_input(
                    g, output) for g in gates)
                if not feeds_xor:
                    swapped.add(output)

            # Rule 4: An AND gate with x and y inputs (but not x00/y00) must feed into an OR gate
            if op == 'AND' and is_input_xy and not is_00:
                feeds_or = any(g['operation'] == 'OR' and has_input(
                    g, output) for g in gates)
                if not feeds_or:
                    swapped.add(output)

        # Sort and join the swapped wires
        result = ",".join(sorted(list(swapped)))
        print(f"Swapped wires: {result}")

    except FileNotFoundError:
        print(f"Error reading the input file: {file_path} not found.")


if __name__ == "__main__":
    main()
