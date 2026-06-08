def check_word(grid, r, c, dr, dc, target):
    """
    Checks if the target word exists starting from (r, c) going in the direction (dr, dc).
    """
    rows = len(grid)
    cols = len(grid[0])

    for i in range(len(target)):
        # Calculate the coordinates of the next letter
        next_r = r + (i * dr)
        next_c = c + (i * dc)

        # Check if the coordinates are out of bounds
        if not (0 <= next_r < rows and 0 <= next_c < cols):
            return False

        # Check if the character matches the target's character at this position
        if grid[next_r][next_c] != target[i]:
            return False

    # If we made it through the loop, the entire word matches
    return True


def main():
    try:
        # 1. Read the word search grid from the input file
        # Make sure "input.txt" is saved in the same directory
        with open("input.txt", "r", encoding="utf-8") as file:
            # .strip() removes newline characters from each line
            grid = [line.strip() for line in file if line.strip()]

        if not grid:
            return

        rows = len(grid)
        cols = len(grid[0])
        target = "XMAS"
        count = 0

        # Define the 8 possible directions (row offset, column offset)
        directions = [
            (0, 1),   # Right
            (0, -1),  # Left
            (1, 0),   # Down
            (-1, 0),  # Up
            (1, 1),   # Down-Right
            (1, -1),  # Down-Left
            (-1, 1),  # Up-Right
            (-1, -1)  # Up-Left
        ]

        # 2. Iterate through every cell in the grid
        for r in range(rows):
            for c in range(cols):
                # 3. From each cell, look in all 8 directions
                for dr, dc in directions:
                    if check_word(grid, r, c, dr, dc, target):
                        count += 1

        # 4. Print the final result
        print(f"Total XMAS count: {count}")

    except FileNotFoundError:
        print("Error: The file 'input.txt' was not found.")


if __name__ == "__main__":
    main()
