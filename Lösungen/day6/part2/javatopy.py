import sys


def get_initial_path(grid, r, c, direction, rows, cols, dr, dc):
    visited = set()
    visited.add((r, c))

    while True:
        nr = r + dr[direction]
        nc = c + dc[direction]

        if nr < 0 or nr >= rows or nc < 0 or nc >= cols:
            break

        if grid[nr][nc] == '#':
            direction = (direction + 1) % 4
        else:
            r, c = nr, nc
            visited.add((r, c))

    return visited


def causes_loop(grid, r, c, direction, rows, cols, dr, dc):
    # Using a set to track visited states (row, col, direction).
    # This is more efficient in Python than re-instantiating a 3D array every time.
    visited_states = set()

    while True:
        state = (r, c, direction)
        if state in visited_states:
            return True  # Loop detected!

        visited_states.add(state)

        nr = r + dr[direction]
        nc = c + dc[direction]

        # Guard leaves the map
        if nr < 0 or nr >= rows or nc < 0 or nc >= cols:
            return False

        if grid[nr][nc] == '#':
            direction = (direction + 1) % 4
        else:
            r, c = nr, nc


def main():
    try:
        with open("input.txt", "r") as f:
            lines = [line.strip() for line in f.readlines()]
    except FileNotFoundError:
        print("input.txt not found.")
        sys.exit(1)

    if not lines:
        print("Input is empty.")
        return

    rows = len(lines)
    cols = len(lines[0])

    # Create a 2D list of characters so we can temporarily add obstacles
    grid = [list(line) for line in lines]

    start_r, start_c, start_dir = -1, -1, -1

    # 0=up, 1=right, 2=down, 3=left
    for r in range(rows):
        for c in range(cols):
            val = grid[r][c]
            if val == '^':
                start_r, start_c, start_dir = r, c, 0
            elif val == '>':
                start_r, start_c, start_dir = r, c, 1
            elif val == 'v':
                start_r, start_c, start_dir = r, c, 2
            elif val == '<':
                start_r, start_c, start_dir = r, c, 3

    if start_r == -1:
        print("Guard not found.")
        return

    dr = [-1, 0, 1, 0]
    dc = [0, 1, 0, -1]

    # 1. Get initial path to identify candidate obstacle positions
    initial_path = get_initial_path(
        grid, start_r, start_c, start_dir, rows, cols, dr, dc)

    # Remove the starting position since we can't place an obstacle where the guard starts
    if (start_r, start_c) in initial_path:
        initial_path.remove((start_r, start_c))

    loop_count = 0

    # 2. Test each candidate position visited in the original path
    for r_cand, c_cand in initial_path:
        # Place temporary obstacle
        grid[r_cand][c_cand] = '#'

        if causes_loop(grid, start_r, start_c, start_dir, rows, cols, dr, dc):
            loop_count += 1

        # Remove temporary obstacle
        grid[r_cand][c_cand] = '.'

    print(f"Possible positions for new obstruction: {loop_count}")


if __name__ == "__main__":
    main()
