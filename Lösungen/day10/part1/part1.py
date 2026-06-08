import os


def solve():
    # Construct the path to input.txt (assuming it's in the same directory as part1.py)
    current_dir = os.path.dirname(os.path.abspath(__file__))
    input_file = os.path.join(current_dir, 'input.txt')

    with open(input_file, 'r') as f:
        grid = [list(map(int, list(line.strip())))
                for line in f if line.strip()]

    rows = len(grid)
    cols = len(grid[0])

    # Find all trailheads (positions with height 0)
    trailheads = []
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == 0:
                trailheads.append((r, c))

    def get_neighbors(r, c):
        directions = [(-1, 0), (1, 0), (0, -1), (0, 1)]
        neighbors = []
        for dr, dc in directions:
            nr, nc = r + dr, c + dc
            if 0 <= nr < rows and 0 <= nc < cols:
                neighbors.append((nr, nc))
        return neighbors

    total_score = 0

    # For each trailhead, find how many unique '9's are reachable
    for start_r, start_c in trailheads:
        # Use a set to keep track of visited cells to prevent infinite loops (though strictly increasing path prevents it)
        # and to find unique reachable '9's
        visited = set()
        visited.add((start_r, start_c))

        # Queue for BFS: stores (row, col)
        queue = [(start_r, start_c)]

        reachable_nines = set()

        while queue:
            r, c = queue.pop(0)
            current_height = grid[r][c]

            if current_height == 9:
                reachable_nines.add((r, c))
                continue

            for nr, nc in get_neighbors(r, c):
                if grid[nr][nc] == current_height + 1:
                    if (nr, nc) not in visited:
                        visited.add((nr, nc))
                        queue.append((nr, nc))

        total_score += len(reachable_nines)

    print("Total score of all trailheads:", total_score)


if __name__ == '__main__':
    solve()
