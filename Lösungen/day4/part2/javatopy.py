def main():
    try:
        # 1. Read the word search grid from the input file
        # Make sure "input.txt" is saved in the same directory
        with open("input.txt", "r", encoding="utf-8") as file:
            grid = [line.strip() for line in file if line.strip()]

        if not grid:
            return

        rows = len(grid)
        cols = len(grid[0])
        count = 0

        # 2. Iterate through the grid.
        # We start at index 1 and stop at length - 1, ignoring the outermost edges.
        # An 'X' needs space on all sides, so an 'A' on the edge can never form an X-MAS.
        for r in range(1, rows - 1):
            for c in range(1, cols - 1):

                # The center of the X must always be 'A'
                if grid[r][c] == 'A':

                    # Grab the four diagonal corners
                    tl = grid[r - 1][c - 1]  # Top-Left
                    br = grid[r + 1][c + 1]  # Bottom-Right
                    tr = grid[r - 1][c + 1]  # Top-Right
                    bl = grid[r + 1][c - 1]  # Bottom-Left

                    # Check if the first diagonal (Top-Left to Bottom-Right) is valid (MAS or SAM)
                    valid_diag1 = (tl == 'M' and br == 'S') or (
                        tl == 'S' and br == 'M')

                    # Check if the second diagonal (Top-Right to Bottom-Left) is valid (MAS or SAM)
                    valid_diag2 = (tr == 'M' and bl == 'S') or (
                        tr == 'S' and bl == 'M')

                    # If both diagonals form MAS/SAM intersecting at 'A', we found an X-MAS!
                    if valid_diag1 and valid_diag2:
                        count += 1

        # 3. Print the final result
        print(f"Total X-MAS count: {count}")

    except FileNotFoundError:
        print("Error: The file 'input.txt' was not found.")


if __name__ == "__main__":
    main()
