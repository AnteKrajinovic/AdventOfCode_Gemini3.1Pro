import re


def solve():
    with open('input.txt', 'r') as f:
        data = f.read().strip().split('\n\n')

    total_tokens = 0
    offset = 10000000000000

    for block in data:
        lines = block.split('\n')

        a_match = re.search(r'Button A: X\+(\d+), Y\+(\d+)', lines[0])
        b_match = re.search(r'Button B: X\+(\d+), Y\+(\d+)', lines[1])
        p_match = re.search(r'Prize: X=(\d+), Y=(\d+)', lines[2])

        ax, ay = int(a_match.group(1)), int(a_match.group(2))
        bx, by = int(b_match.group(1)), int(b_match.group(2))
        px, py = int(p_match.group(1)) + offset, int(p_match.group(2)) + offset

        # Solving the linear equations:
        # a * ax + b * bx = px
        # a * ay + b * by = py

        # Multiply first eq by by and second by bx:
        # a * ax * by + b * bx * by = px * by
        # a * ay * bx + b * bx * by = py * bx
        # Subtracting second from first gives:
        # a * (ax * by - ay * bx) = px * by - py * bx

        determinant = ax * by - ay * bx

        if determinant != 0:
            a_numerator = px * by - py * bx

            # Check if a is an integer
            if a_numerator % determinant == 0:
                a = a_numerator // determinant

                b_numerator = px - a * ax

                # Check if b is an integer
                if b_numerator % bx == 0:
                    b = b_numerator // bx

                    # Ensure presses are positive
                    if a >= 0 and b >= 0:
                        total_tokens += a * 3 + b * 1

    print(f"Fewest tokens to win all possible prizes: {total_tokens}")


if __name__ == "__main__":
    solve()
