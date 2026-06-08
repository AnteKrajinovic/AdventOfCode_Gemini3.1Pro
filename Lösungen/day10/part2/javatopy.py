import os


def dfs(grid, r, c, rows, cols, memo):
    # If we've already calculated the number of paths from this cell, return it
    if memo[r][c] != -1:
        return memo[r][c]

    # Base case: If we successfully reached a '9', this counts as 1 valid trail
    if grid[r][c] == 9:
        memo[r][c] = 1
        return 1

    paths = 0
    current_height = grid[r][c]

    # Directions: Up, Down, Left, Right
    directions = [(-1, 0), (1, 0), (0, -1), (0, 1)]

    for dr, dc in directions:
        nr = r + dr
        nc = c + dc

        # Check bounds and if the next step increases the height by exactly 1
        if 0 <= nr < rows and 0 <= nc < cols:
            if grid[nr][nc] == current_height + 1:
                paths += dfs(grid, nr, nc, rows, cols, memo)

    # Cache the result for this cell
    memo[r][c] = paths
    return paths


def main():
    # Adjust the file path if required
    file_path = r"f:\uni\bachelor projekt\day10\input.txt"
    if not os.path.exists(file_path):
        file_path = "input.txt"  # Fallback for local testing

    try:
        with open(file_path, "r") as file:
            map_lines = [line.strip() for line in file if line.strip()]
    except FileNotFoundError:
        print("An error occurred trying to read the file.")
        return

    rows = len(map_lines)
    if rows == 0:
        return
    cols = len(map_lines[0])

    grid = [[-1 for _ in range(cols)] for _ in range(rows)]

    for r in range(rows):
        for c in range(cols):
            ch = map_lines[r][c]
            if '0' <= ch <= '9':
                grid[r][c] = int(ch)

    # Use a memoization table to store the number of valid paths from a given cell
    # -1 indicates the cell hasn't been evaluated yet
    memo = [[-1 for _ in range(cols)] for _ in range(rows)]

    total_rating = 0

    # Find all '0's (trailheads) and sum their ratings
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == 0:
                total_rating += dfs(grid, r, c, rows, cols, memo)

    print(f"The sum of the ratings of all trailheads is: {total_rating}")


if __name__ == "__main__":
    import sys
    # Increase recursion depth just in case, though the max depth here is 10 (0 to 9)
    sys.setrecursionlimit(2000)
    main()
