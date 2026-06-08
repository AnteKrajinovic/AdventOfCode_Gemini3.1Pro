import re


def solve():
    # Read the input directly from the text provided by the user
    # Alternatively, you can save it to an input.txt file
    with open('input.txt', 'r') as f:
        data = f.read().strip().split('\n\n')

    total_tokens = 0

    for block in data:
        lines = block.split('\n')

        # Parse the X and Y movement/locations from the input blocks
        a_match = re.search(r'Button A: X\+(\d+), Y\+(\d+)', lines[0])
        b_match = re.search(r'Button B: X\+(\d+), Y\+(\d+)', lines[1])
        p_match = re.search(r'Prize: X=(\d+), Y=(\d+)', lines[2])

        ax, ay = int(a_match.group(1)), int(a_match.group(2))
        bx, by = int(b_match.group(1)), int(b_match.group(2))
        px, py = int(p_match.group(1)), int(p_match.group(2))

        min_tokens = float('inf')

        # Try all combinations of button A and B presses up to 100
        for a in range(101):
            for b in range(101):
                # Check if the claw exactly aligns with the prize
                if a * ax + b * bx == px and a * ay + b * by == py:
                    tokens = a * 3 + b * 1
                    if tokens < min_tokens:
                        min_tokens = tokens

        # If we successfully found a valid combination, add it to our total
        if min_tokens != float('inf'):
            total_tokens += min_tokens

    print(f"Fewest tokens to win all possible prizes: {total_tokens}")


if __name__ == "__main__":
    solve()
