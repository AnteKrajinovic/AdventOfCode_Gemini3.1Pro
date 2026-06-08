import os


def main():
    # Read the input from input.txt located in the same directory
    input_path = os.path.join(os.path.dirname(__file__), 'input.txt')

    try:
        with open(input_path, 'r') as f:
            content = f.read()
    except FileNotFoundError:
        print("input.txt not found!")
        return

    # Split into map and moves
    parts = content.strip().split("\n\n")
    if len(parts) < 2:
        parts = content.strip().split("\r\n\r\n")  # Try Windows line endings
        if len(parts) < 2:
            return

    # Parse the map
    map_lines = parts[0].splitlines()
    grid = [list(line) for line in map_lines]

    ry, rx = -1, -1
    for i in range(len(grid)):
        for j in range(len(grid[i])):
            if grid[i][j] == '@':
                ry, rx = i, j
                break
        if ry != -1:
            break

    # Parse the moves, removing any newline characters
    moves = parts[1].replace("\n", "").replace("\r", "")

    # Movement directions mapped to (dx, dy)
    directions = {
        '^': (0, -1),
        'v': (0, 1),
        '<': (-1, 0),
        '>': (1, 0)
    }

    # Simulate movements
    for move in moves:
        if move not in directions:
            continue

        dx, dy = directions[move]
        ny, nx = ry + dy, rx + dx

        if grid[ny][nx] == '.':
            # If the next tile is empty, just move the robot
            grid[ny][nx] = '@'
            grid[ry][rx] = '.'
            ry, rx = ny, nx

        elif grid[ny][nx] == 'O':
            # If the next tile is a box, check if there's an empty space to push into
            cy, cx = ny, nx
            while grid[cy][cx] == 'O':
                cy += dy
                cx += dx

            if grid[cy][cx] == '.':
                # Push the boxes
                grid[cy][cx] = 'O'
                grid[ny][nx] = '@'
                grid[ry][rx] = '.'
                ry, rx = ny, nx

            # If it was a '#', nothing moves

    # Calculate the sum of all boxes' GPS coordinates
    total_sum = 0
    for i in range(len(grid)):
        for j in range(len(grid[i])):
            if grid[i][j] == 'O':
                total_sum += 100 * i + j

    print(total_sum)


if __name__ == "__main__":
    main()
