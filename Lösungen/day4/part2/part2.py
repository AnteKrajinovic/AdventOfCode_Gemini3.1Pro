def solve_part2(grid_text):
    # Parse the input into a 2D list of characters
    grid = [list(line.strip()) for line in grid_text.strip().split('\n')]
    if not grid:
        return 0

    rows = len(grid)
    cols = len(grid[0])
    count = 0

    # We only need to check the inner grid since an 'A' on the edge can't form an 'X'
    for r in range(1, rows - 1):
        for c in range(1, cols - 1):
            if grid[r][c] == 'A':
                # Grab the corners of the 3x3 block around the 'A'
                tl = grid[r-1][c-1]  # Top-Left
                br = grid[r+1][c+1]  # Bottom-Right
                tr = grid[r-1][c+1]  # Top-Right
                bl = grid[r+1][c-1]  # Bottom-Left

                # Check main diagonal (Top-Left to Bottom-Right)
                valid_main = (tl == 'M' and br == 'S') or (
                    tl == 'S' and br == 'M')

                # Check anti-diagonal (Top-Right to Bottom-Left)
                valid_anti = (tr == 'M' and bl == 'S') or (
                    tr == 'S' and bl == 'M')

                # If both diagonals spell MAS (forwards or backwards), it's an X-MAS
                if valid_main and valid_anti:
                    count += 1

    return count


if __name__ == "__main__":
    example_input = """MMMSXXMASM
MSAMXMSMSA
AMXSXMAAMM
MSAMASMSMX
XMASAMXAMM
XXAMMXXAMA
SMSMSASXSS
SAXAMASAAA
MAMMMXMMMM
MXMXAXMASX"""

    result = solve_part2(example_input)
    print(f"An X-MAS appears {result} times.")

    # To run with your actual input from a file:
    with open('input.txt', 'r') as f:
        print(solve_part2(f.read()))
