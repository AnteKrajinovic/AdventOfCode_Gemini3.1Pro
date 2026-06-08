import math


def solve_day8_part2(input_text):
    # Parse the input into a 2D list of lines
    lines = input_text.strip().split('\n')
    rows = len(lines)
    cols = len(lines[0])

    # Locate all antennas, grouped by frequency
    antennas = {}
    for r in range(rows):
        for c in range(cols):
            char = lines[r][c]
            if char != '.':
                if char not in antennas:
                    antennas[char] = []
                antennas[char].append((r, c))

    # Use a set to store unique antinode coordinates
    unique_antinodes = set()

    # Process each frequency group
    for freq, coords in antennas.items():
        n = len(coords)

        # If there's less than 2 antennas of this frequency, they can't form a line
        if n < 2:
            continue

        # Compare every pair of antennas in this frequency group
        for i in range(n):
            for j in range(i + 1, n):
                r1, c1 = coords[i]
                r2, c2 = coords[j]

                # Calculate the distance vector between the pair
                dr = r2 - r1
                dc = c2 - c1

                # Simplify the vector to the smallest integer step (using GCD)
                # This ensures we don't miss any intermediate grid points on the line
                g = math.gcd(abs(dr), abs(dc))
                dr_step = dr // g
                dc_step = dc // g

                # Trace forwards along the line from the first antenna
                curr_r, curr_c = r1, c1
                while 0 <= curr_r < rows and 0 <= curr_c < cols:
                    unique_antinodes.add((curr_r, curr_c))
                    curr_r += dr_step
                    curr_c += dc_step

                # Trace backwards along the line from the first antenna
                curr_r, curr_c = r1, c1
                while 0 <= curr_r < rows and 0 <= curr_c < cols:
                    unique_antinodes.add((curr_r, curr_c))
                    curr_r -= dr_step
                    curr_c -= dc_step

    return len(unique_antinodes)


if __name__ == "__main__":
    with open("input.txt", "r") as f:
        input_text = f.read()

    result = solve_day8_part2(input_text)
    print(f"Total unique antinode locations (Part 2): {result}")
