import re


def main():
    width = 101
    height = 103

    robots = []

    # Read the input
    with open('input.txt', 'r') as f:
        for line in f:
            line = line.strip()
            if not line:
                continue

            match = re.search(r'p=(-?\d+),(-?\d+) v=(-?\d+),(-?\d+)', line)
            if not match:
                continue

            p_x, p_y, v_x, v_y = map(int, match.groups())
            robots.append({'px': p_x, 'py': p_y, 'vx': v_x, 'vy': v_y})

    # The maximum possible unique ticks before the pattern perfectly repeats
    # is width * height (101 * 103 = 10403)
    max_seconds = width * height

    for seconds in range(max_seconds):
        positions = set()
        overlap = False

        for robot in robots:
            # Calculate the current position of the robot for this second
            f_x = (robot['px'] + robot['vx'] * seconds) % width
            f_y = (robot['py'] + robot['vy'] * seconds) % height

            # If the position is already in the set, we have an overlap
            if (f_x, f_y) in positions:
                overlap = True
                break

            positions.add((f_x, f_y))

        # If there are no overlapping robots, we likely found our Easter egg!
        if not overlap:
            print(
                f"The robots display the Easter egg at exactly {seconds} seconds.")

            # (Optional) Print the grid to actually see the tree!
            print("\nMap:")
            for y in range(height):
                row = ""
                for x in range(width):
                    if (x, y) in positions:
                        row += "#"
                    else:
                        row += "."
                print(row)
            break


if __name__ == "__main__":
    main()
