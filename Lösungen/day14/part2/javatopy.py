import re
import sys


def print_grid(positions, width, height):
    print("\nThe Easter Egg Picture:")
    for y in range(height):
        # Build the string for the current row
        row = ["#" if (x, y) in positions else "." for x in range(width)]
        print("".join(row))


def main():
    input_file = "input.txt"  # Ensure the input is saved in this file
    width = 101
    height = 103

    robots = []
    pattern = re.compile(r"p=(-?\d+),(-?\d+) v=(-?\d+),(-?\d+)")

    try:
        with open(input_file, 'r') as f:
            for line in f:
                match = pattern.search(line)
                if match:
                    px = int(match.group(1))
                    py = int(match.group(2))
                    vx = int(match.group(3))
                    vy = int(match.group(4))
                    robots.append((px, py, vx, vy))
    except FileNotFoundError:
        print(f"Error reading the file: {input_file} not found.")
        sys.exit(1)

    # The sequence repeats every (width * height) seconds because 101 and 103 are prime.
    max_seconds = width * height

    for time in range(1, max_seconds + 1):
        positions = set()
        overlap = False

        for px, py, vx, vy in robots:
            # Calculate position at the current second
            # Python's modulo operator handles negative numbers automatically
            x = (px + vx * time) % width
            y = (py + vy * time) % height

            # If the position is already in the set, we have an overlap
            if (x, y) in positions:
                overlap = True
                break  # Early exit for this second if an overlap is found

            positions.add((x, y))

        # If no robots overlapped, we likely found the tree!
        if not overlap:
            print(
                f"Fewest number of seconds to display the Easter egg: {time}")

            # Print the tree to the console to verify
            print_grid(positions, width, height)
            break


if __name__ == "__main__":
    main()
