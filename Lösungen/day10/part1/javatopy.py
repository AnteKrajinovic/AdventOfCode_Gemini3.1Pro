import os


def dfs(grid, r, c, rows, cols, current_height, reachable_nines, visited):
    # Bounds check
    if r < 0 or r >= rows or c < 0 or c >= cols:
        return

    # Valid height check
    if grid[r][c] != current_height:
        return

    # Base case: reached a 9
    if current_height == 9:
        reachable_nines.add((r, c))
        return

    visited[r][c] = True

    # Try all 4 directions (Up, Down, Left, Right)
    directions = [(-1, 0), (1, 0), (0, -1), (0, 1)]

    for dr, dc in directions:
        nr = r + dr
        nc = c + dc
        if 0 <= nr < rows and 0 <= nc < cols and not visited[nr][nc]:
            dfs(grid, nr, nc, rows, cols, current_height +
                1, reachable_nines, visited)

    # Backtrack
    visited[r][c] = False


def calculate_trailhead_score(grid, start_row, start_col, rows, cols):
    reachable_nines = set()
    # Create a 2D boolean array initialized to False
    visited = [[False for _ in range(cols)] for _ in range(rows)]

    dfs(grid, start_row, start_col, rows, cols, 0, reachable_nines, visited)
    return len(reachable_nines)


def main():
    # Adjust the file path if required
    file_path = r"f:\uni\bachelor projekt\day10\input.txt"
    if not os.path.exists(file_path):
        file_path = "input.txt"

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

    # Initialize the grid with -1
    grid = [[-1 for _ in range(cols)] for _ in range(rows)]

    for r in range(rows):
        for c in range(cols):
            ch = map_lines[r][c]
            if '0' <= ch <= '9':
                grid[r][c] = int(ch)

    total_score = 0

    # Look for all '0's and compute their scores
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == 0:
                total_score += calculate_trailhead_score(
                    grid, r, c, rows, cols)

    print(f"The sum of the scores of all trailheads is: {total_score}")


if __name__ == "__main__":
    main()
