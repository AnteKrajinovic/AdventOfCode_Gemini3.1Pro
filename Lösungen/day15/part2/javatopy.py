import os
import sys

# Increase recursion depth just in case the warehouse and contiguous box chains are massive
sys.setrecursionlimit(2000)


def can_move(grid, y, x, dy, dx):
    c = grid[y][x]
    if c == '.':
        return True
    if c == '#':
        return False

    if c in '[]':
        if dx != 0:
            # Horizontal push is linear
            return can_move(grid, y, x + dx, dy, dx)
        else:
            # Vertical push tests both parts of the box recursively
            if c == '[':
                return can_move(grid, y + dy, x, dy, dx) and can_move(grid, y + dy, x + 1, dy, dx)
            else:  # c == ']'
                return can_move(grid, y + dy, x - 1, dy, dx) and can_move(grid, y + dy, x, dy, dx)

    if c == '@':
        return can_move(grid, y + dy, x + dx, dy, dx)

    return False


def do_move(grid, y, x, dy, dx):
    c = grid[y][x]
    if c == '.':
        return  # Safety return, duplicate nested calls may target empty dots

    if c in '[]':
        if dx != 0:
            # Horizontal shift
            do_move(grid, y, x + dx, dy, dx)
            grid[y][x + dx] = grid[y][x]
            grid[y][x] = '.'
        else:
            # Vertical shift needs to move both parts
            if c == '[':
                do_move(grid, y + dy, x, dy, dx)
                do_move(grid, y + dy, x + 1, dy, dx)
                grid[y + dy][x] = '['
                grid[y + dy][x + 1] = ']'
                grid[y][x] = '.'
                grid[y][x + 1] = '.'
            else:  # c == ']'
                do_move(grid, y + dy, x - 1, dy, dx)
                do_move(grid, y + dy, x, dy, dx)
                grid[y + dy][x - 1] = '['
                grid[y + dy][x] = ']'
                grid[y][x - 1] = '.'
                grid[y][x] = '.'
    elif c == '@':
        # Move the robot
        do_move(grid, y + dy, x + dx, dy, dx)
        grid[y + dy][x + dx] = '@'
        grid[y][x] = '.'


def main():
    if not os.path.exists("input.txt"):
        print("Error: input.txt not found in the current directory.")
        return

    with open("input.txt", "r") as f:
        content = f.read()

    map_lines = []
    moves = ""

    parsing_map = True
    for line in content.splitlines():
        if not line.strip():
            parsing_map = False
            continue
        if parsing_map:
            map_lines.append(line)
        else:
            moves += line.strip()

    # Build the scaled-up warehouse map
    grid = []
    ry, rx = -1, -1

    for i, orig in enumerate(map_lines):
        row = []
        for j, c in enumerate(orig):
            if c == '#':
                row.extend(['#', '#'])
            elif c == 'O':
                row.extend(['[', ']'])
            elif c == '.':
                row.extend(['.', '.'])
            elif c == '@':
                row.extend(['@', '.'])
                ry = i
                rx = len(row) - 2
        grid.append(row)

    # Execute movements
    for m in moves:
        dy, dx = 0, 0
        if m == '^':
            dy = -1
        elif m == 'v':
            dy = 1
        elif m == '<':
            dx = -1
        elif m == '>':
            dx = 1
        else:
            continue

        # If the move is fully valid and has clearance, recursively mutate the grid
        if can_move(grid, ry, rx, dy, dx):
            # To mirror Java exactly, we ensure we calculate and perform the move in-place
            do_move(grid, ry, rx, dy, dx)
            ry += dy
            rx += dx

    # Sum up the GPS coordinates
    ans = 0
    for i in range(len(grid)):
        for j in range(len(grid[i])):
            if grid[i][j] == '[':
                ans += 100 * i + j

    print(ans)


if __name__ == '__main__':
    main()
