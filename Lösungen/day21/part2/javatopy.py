NUMPAD = [
    ['7', '8', '9'],
    ['4', '5', '6'],
    ['1', '2', '3'],
    [' ', '0', 'A']
]

DIRPAD = [
    [' ', '^', 'A'],
    ['<', 'v', '>']
]

# Memoization map to prevent exponential overlapping calculations
# Keys are tuples of (start_char, end_char, depth)
memo = {}


def get_sequence_cost(sequence: str, depth: int, is_numpad: bool) -> int:
    total_cost = 0
    current_pos = 'A'  # Robots always start pointing at 'A'
    for next_char in sequence:
        total_cost += get_cost(current_pos, next_char, depth, is_numpad)
        current_pos = next_char
    return total_cost


def get_cost(start: str, end: str, depth: int, is_numpad: bool) -> int:
    # At depth 0 (user physical typing), a single button press costs 1 unit
    if depth == 0:
        return 1

    state = (start, end, depth)
    if state in memo:
        return memo[state]

    pad = NUMPAD if is_numpad else DIRPAD
    paths = get_shortest_paths(pad, start, end)

    min_cost = float('inf')
    for path in paths:
        cost = get_sequence_cost(path, depth - 1, False)
        min_cost = min(min_cost, cost)

    memo[state] = min_cost
    return min_cost


def find_position(pad: list[list[str]], char: str) -> tuple[int, int]:
    for r, row in enumerate(pad):
        for c, val in enumerate(row):
            if val == char:
                return r, c
    raise ValueError(f"Character not found: {char}")


def get_shortest_paths(pad: list[list[str]], start: str, end: str) -> list[str]:
    start_pos = find_position(pad, start)
    end_pos = find_position(pad, end)
    space_pos = find_position(pad, ' ')

    paths = []

    def generate_paths(current: tuple[int, int], target: tuple[int, int], current_path: list[str]):
        # Stop and confirm path if we've arrived at the target button
        if current == target:
            # Must press 'A' at the end to trigger the action
            paths.append("".join(current_path) + "A")
            return

        # If the robot accidentally points at the empty gap, discard this path immediately
        if current == space_pos:
            return

        # Try moving horizontally
        if current[1] != target[1]:
            step = 1 if current[1] < target[1] else -1
            direction = '>' if step == 1 else '<'
            current_path.append(direction)
            generate_paths((current[0], current[1] +
                           step), target, current_path)
            current_path.pop()

        # Try moving vertically
        if current[0] != target[0]:
            step = 1 if current[0] < target[0] else -1
            direction = 'v' if step == 1 else '^'
            current_path.append(direction)
            generate_paths(
                (current[0] + step, current[1]), target, current_path)
            current_path.pop()

    generate_paths(start_pos, end_pos, [])
    return paths


def main():
    codes = ["382A", "176A", "463A", "083A", "789A"]
    total_complexity = 0

    for code in codes:
        # Depth 26: 1 Numeric Keypad + 25 Directional Keypads
        length = get_sequence_cost(code, 26, True)

        # Extract the numeric value ignoring leading zeros natively by casting to int
        numeric_value = int(code[:-1])

        print(f"{code}: {length} * {numeric_value}")
        total_complexity += length * numeric_value

    print(f"Total Complexity: {total_complexity}")


if __name__ == "__main__":
    main()
