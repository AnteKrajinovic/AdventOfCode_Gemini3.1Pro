import re


def main():
    width = 101
    height = 103
    seconds = 100

    mid_x = width // 2
    mid_y = height // 2

    q1 = q2 = q3 = q4 = 0

    with open('input.txt', 'r') as f:
        for line in f:
            line = line.strip()
            if not line:
                continue

            # Parse the position and velocity from the line
            match = re.search(r'p=(-?\d+),(-?\d+) v=(-?\d+),(-?\d+)', line)
            if not match:
                continue

            p_x, p_y, v_x, v_y = map(int, match.groups())

            # Calculate the final position using modulo arithmetic
            # Python's modulo operator correctly handles negative numbers for wrapping
            f_x = (p_x + v_x * seconds) % width
            f_y = (p_y + v_y * seconds) % height

            # Sort into quadrants, ignoring robots on the middle lines
            if f_x < mid_x and f_y < mid_y:
                q1 += 1
            elif f_x > mid_x and f_y < mid_y:
                q2 += 1
            elif f_x < mid_x and f_y > mid_y:
                q3 += 1
            elif f_x > mid_x and f_y > mid_y:
                q4 += 1

    safety_factor = q1 * q2 * q3 * q4
    print(f"The safety factor after {seconds} seconds is: {safety_factor}")


if __name__ == "__main__":
    main()
