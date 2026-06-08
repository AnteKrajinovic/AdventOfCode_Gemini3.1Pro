def solve():
    with open("input.txt", "r") as f:
        # Read the file and split into map and moves
        parts = f.read().strip().split("\n\n")

    grid = [list(row) for row in parts[0].splitlines()]
    moves = parts[1].replace("\n", "")

    # Find the starting position of the robot
    rx, ry = 0, 0
    for y, row in enumerate(grid):
        for x, cell in enumerate(row):
            if cell == '@':
                rx, ry = x, y
                break

    # Define directional vectors
    dirs = {'^': (0, -1), 'v': (0, 1), '<': (-1, 0), '>': (1, 0)}

    # Process each move
    for m in moves:
        dx, dy = dirs[m]
        nx, ny = rx + dx, ry + dy

        if grid[ny][nx] == '#':
            # Wall in front, nothing moves
            continue
        elif grid[ny][nx] == '.':
            # Empty space, robot moves
            grid[ry][rx] = '.'
            rx, ry = nx, ny
            grid[ry][rx] = '@'
        elif grid[ny][nx] == 'O':
            # Box in front, find the end of the line of boxes
            cx, cy = nx, ny
            while grid[cy][cx] == 'O':
                cx += dx
                cy += dy

            if grid[cy][cx] == '#':
                # Line of boxes blocked by a wall, nothing moves
                continue
            elif grid[cy][cx] == '.':
                # Empty space after boxes, everything shifts
                grid[cy][cx] = 'O'      # The last box moves to the empty space
                # The robot moves to the first box's space
                grid[ny][nx] = '@'
                grid[ry][rx] = '.'      # The robot's old space becomes empty
                rx, ry = nx, ny

    # Compute GPS coordinates
    ans = 0
    for y, row in enumerate(grid):
        for x, cell in enumerate(row):
            if cell == 'O':
                ans += 100 * y + x

    print(ans)


if __name__ == "__main__":
    solve()
