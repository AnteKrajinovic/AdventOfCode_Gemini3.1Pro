def solve(input_file="input.txt"):
    # Read the grid
    with open(input_file, 'r') as f:
        grid = [list(line.rstrip('\n')) for line in f.readlines()]

    rows = len(grid)
    cols = len(grid[0])

    # Directions: (d_row, d_col)
    # 0 = up, 1 = right, 2 = down, 3 = left
    directions = [(-1, 0), (0, 1), (1, 0), (0, -1)]

    # Find the guard's starting position
    r, c = -1, -1
    dir_idx = 0
    for i in range(rows):
        for j in range(cols):
            if grid[i][j] in '^>v<':
                r, c = i, j
                if grid[i][j] == '^':
                    dir_idx = 0
                elif grid[i][j] == '>':
                    dir_idx = 1
                elif grid[i][j] == 'v':
                    dir_idx = 2
                elif grid[i][j] == '<':
                    dir_idx = 3
                # Remove the guard from the grid to treat it as a walkable space
                grid[i][j] = '.'
                break
        if r != -1:
            break

    visited = set()
    visited.add((r, c))

    while True:
        # Calculate next position
        dr, dc = directions[dir_idx]
        nr, nc = r + dr, c + dc

        # Check if the guard leaves the mapped area
        if not (0 <= nr < rows and 0 <= nc < cols):
            break

        # Check for obstacle
        if grid[nr][nc] == '#':
            # Turn right
            dir_idx = (dir_idx + 1) % 4
        else:
            # Step forward
            r, c = nr, nc
            visited.add((r, c))

    print("Distinct positions visited:", len(visited))


if __name__ == '__main__':
    solve()
