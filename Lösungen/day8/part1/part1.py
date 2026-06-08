def solve_day8_part1(input_text):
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
        # Compare every pair of antennas in this frequency group
        for i in range(n):
            for j in range(i + 1, n):
                r1, c1 = coords[i]
                r2, c2 = coords[j]

                # Calculate the distance vector between the pair
                dr = r2 - r1
                dc = c2 - c1

                # Antinode 1 (on the far side of antenna 1)
                ar1 = r1 - dr
                ac1 = c1 - dc

                # Antinode 2 (on the far side of antenna 2)
                ar2 = r2 + dr
                ac2 = c2 + dc

                # Check if antinodes are within grid bounds
                if 0 <= ar1 < rows and 0 <= ac1 < cols:
                    unique_antinodes.add((ar1, ac1))
                if 0 <= ar2 < rows and 0 <= ac2 < cols:
                    unique_antinodes.add((ar2, ac2))

    return len(unique_antinodes)


if __name__ == "__main__":
    with open("input.txt", "r") as f:
        input_text = f.read()

    result = solve_day8_part1(input_text)
    print(f"Total unique antinode locations: {result}")
