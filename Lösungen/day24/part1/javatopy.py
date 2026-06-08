import sys


def main():
    file_path = "input.txt"  # Make sure the path matches your input file path

    try:
        with open(file_path, 'r') as f:
            lines = f.read().splitlines()

        wire_values = {}
        gates = []

        parsing_gates = False

        # Parse input file
        for line in lines:
            line = line.strip()

            if not line:
                parsing_gates = True
                continue

            if not parsing_gates:
                # Parse initial wire values (e.g., "x00: 1")
                parts = line.split(": ")
                wire_values[parts[0]] = int(parts[1])
            else:
                # Parse gate logic (e.g., "x00 AND y00 -> z00")
                # parts[0] = input1, parts[1] = operation, parts[2] = input2, parts[3] = "->", parts[4] = output
                parts = line.split(" ")
                gates.append({
                    'input1': parts[0],
                    'operation': parts[1],
                    'input2': parts[2],
                    'output': parts[4]
                })

        # Simulate gates
        changed = True
        while changed:
            changed = False

            for gate in gates:
                # If the output is not yet calculated, and both inputs are available
                if (gate['output'] not in wire_values and
                    gate['input1'] in wire_values and
                        gate['input2'] in wire_values):

                    val1 = wire_values[gate['input1']]
                    val2 = wire_values[gate['input2']]
                    result = 0

                    # Execute gate operation
                    if gate['operation'] == "AND":
                        result = val1 & val2
                    elif gate['operation'] == "OR":
                        result = val1 | val2
                    elif gate['operation'] == "XOR":
                        result = val1 ^ val2

                    wire_values[gate['output']] = result
                    changed = True  # Mark as changed, so simulation continues

        # Extract the 'z' wires and sort them descending (z12, z11, ..., z00)
        z_wires = sorted([wire for wire in wire_values.keys()
                         if wire.startswith('z')], reverse=True)

        # Form the binary string and convert it to a decimal number
        decimal_result = 0
        for z_wire in z_wires:
            bit = wire_values[z_wire]
            decimal_result = (decimal_result << 1) | bit

        print(f"Output on the wires starting with z: {decimal_result}")

    except FileNotFoundError:
        print(f"Error reading the input file: {file_path} not found.")


if __name__ == "__main__":
    main()
