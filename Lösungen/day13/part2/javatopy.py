import re


def main():
    file_path = "input.txt"
    total_tokens = 0
    offset = 10000000000000

    button_a_pattern = re.compile(r"Button A: X\+(\d+), Y\+(\d+)")
    button_b_pattern = re.compile(r"Button B: X\+(\d+), Y\+(\d+)")
    prize_pattern = re.compile(r"Prize: X=(\d+), Y=(\d+)")

    try:
        with open(file_path, "r") as f:
            lines = f.read().splitlines()

        i = 0
        while i < len(lines):
            if not lines[i].strip():
                i += 1
                continue

            # Parse the three lines for A, B, and Prize
            ma = button_a_pattern.search(lines[i])
            mb = button_b_pattern.search(lines[i+1])
            mp = prize_pattern.search(lines[i+2])

            if ma and mb and mp:
                ax, ay = int(ma.group(1)), int(ma.group(2))
                bx, by = int(mb.group(1)), int(mb.group(2))

                # Add the Part 2 offset to the prize coordinates
                px = int(mp.group(1)) + offset
                py = int(mp.group(2)) + offset

                # Solve using Cramer's rule
                # ax * a + bx * b = px
                # ay * a + by * b = py
                d = ax * by - ay * bx
                da = px * by - py * bx
                db = ax * py - ay * px

                if d != 0:
                    if da % d == 0 and db % d == 0:
                        a = da // d
                        b = db // d
                        # The 100 press limit is removed in Part 2, but presses must still be non-negative
                        if a >= 0 and b >= 0:
                            total_tokens += a * 3 + b * 1

            i += 3  # Skip past the parsed block

        print(
            f"Fewest tokens to win all possible prizes (Part 2): {total_tokens}")

    except FileNotFoundError:
        print(f"Error: Could not find '{file_path}'")
    except Exception as e:
        print(f"An error occurred: {e}")


if __name__ == "__main__":
    main()
