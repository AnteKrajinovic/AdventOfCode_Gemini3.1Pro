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
    start_r, start_c = -1, -1
    start_dir = 0
    for i in range(rows):
        for j in range(cols):
            if grid[i][j] in '^>v<':
                start_r, start_c = i, j
                if grid[i][j] == '^':
                    start_dir = 0
                elif grid[i][j] == '>':
                    start_dir = 1
                elif grid[i][j] == 'v':
                    start_dir = 2
                elif grid[i][j] == '<':
                    start_dir = 3
                # Remove the guard from the grid to treat it as a walkable space
                grid[i][j] = '.'
                break
        if start_r != -1:
            break

    # First, simulate the guard's normal path without any new obstacles
    # to find out which positions the guard actually visits.
    normal_visited = set()
    r, c, dir_idx = start_r, start_c, start_dir

    while True:
        normal_visited.add((r, c))
        dr, dc = directions[dir_idx]
        nr, nc = r + dr, c + dc

        if not (0 <= nr < rows and 0 <= nc < cols):
            break

        if grid[nr][nc] == '#':
            dir_idx = (dir_idx + 1) % 4
        else:
            r, c = nr, nc

    # Remove the starting position since we can't place an obstacle there
    normal_visited.discard((start_r, start_c))

    loop_positions_count = 0

    # Test placing an obstacle at each position along the normal path
    for obs_r, obs_c in normal_visited:
        # Simulate the run with the new obstacle
        r, c, dir_idx = start_r, start_c, start_dir

        # We need to track the position AND direction to detect a loop
        visited_states = set()

        while True:
            state = (r, c, dir_idx)
            if state in visited_states:
                # We've been in exactly this state before, so it's a loop
                loop_positions_count += 1
                break

            visited_states.add(state)

            dr, dc = directions[dirIdx := dir_idx]
            nr, nc = r + dr, c + dc

            if not (0 <= nr < rows and 0 <= nc < cols):
                # Guard escaped, not a loop
                break

            # Treat the candidate coordinate as if it's an `#`
            if grid[nr][nc] == '#' or (nr == obs_r and nc == obs_c):
                dir_idx = (dir_idx + 1) % 4
            else:
                r, c = nr, nc

    print("Options to create a loop:", loop_positions_count)


if __name__ == '__main__':
    solve()
