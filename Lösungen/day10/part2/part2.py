import os


def solve():
    # Construct the path to input.txt (assuming it's in the same directory as part2.py)
    current_dir = os.path.dirname(os.path.abspath(__file__))
    input_file = os.path.join(current_dir, 'input.txt')

    with open(input_file, 'r') as f:
        grid = [list(map(int, list(line.strip())))
                for line in f if line.strip()]

    rows = len(grid)
    cols = len(grid[0])

    # Memoization dictionary to store the number of valid paths from a given cell
    # Key: (row, col) -> Value: number of distinct trails to a '9'
    memo = {}

    def count_distinct_trails(r, c):
        # If we already computed the paths from this cell, return the cached result
        if (r, c) in memo:
            return memo[(r, c)]

        # Base case: we reached a peak! This counts as 1 valid trail.
        if grid[r][c] == 9:
            return 1

        trails_from_here = 0
        current_height = grid[r][c]

        # Check all 4 directions for exactly +1 height
        directions = [(-1, 0), (1, 0), (0, -1), (0, 1)]
        for dr, dc in directions:
            nr, nc = r + dr, c + dc
            if 0 <= nr < rows and 0 <= nc < cols:
                # The slope must increase by exactly 1
                if grid[nr][nc] == current_height + 1:
                    trails_from_here += count_distinct_trails(nr, nc)

        # Cache the result for this cell before returning
        memo[(r, c)] = trails_from_here
        return trails_from_here

    total_rating = 0

    # Start a search from every trailhead (0)
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == 0:
                total_rating += count_distinct_trails(r, c)

    print("Total rating of all trailheads:", total_rating)


if __name__ == '__main__':
    solve()
