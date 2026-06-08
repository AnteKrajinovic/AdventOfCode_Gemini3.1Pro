def solve():
    with open("input.txt", "r") as f:
        # Read the file and split into map and moves
        parts = f.read().strip().split("\n\n")

    grid_part = parts[0]
    # Scale up the grid
    grid_part = grid_part.replace("#", "##")
    grid_part = grid_part.replace("O", "[]")
    grid_part = grid_part.replace(".", "..")
    grid_part = grid_part.replace("@", "@.")

    grid = [list(row) for row in grid_part.splitlines()]
    moves = parts[1].replace("\n", "")

    # Find the starting position of the robot
    rx, ry = 0, 0
    for y, row in enumerate(grid):
        for x, cell in enumerate(row):
            if cell == '@':
                rx, ry = x, y
                break

    # Defines vectors
    dirs = {'^': (0, -1), 'v': (0, 1), '<': (-1, 0), '>': (1, 0)}

    for m in moves:
        dx, dy = dirs[m]

        # Horizontal moving is simpler, similar to Part 1 logic but scanning linearly
        if dy == 0:
            nx, ny = rx + dx, ry + dy
            if grid[ny][nx] == '#':
                continue
            elif grid[ny][nx] == '.':
                grid[ry][rx] = '.'
                rx, ry = nx, ny
                grid[ry][rx] = '@'
            elif grid[ny][nx] in ['[', ']']:
                cx, cy = nx, ny
                while grid[cy][cx] in ['[', ']']:
                    cx += dx
                    cy += dy

                if grid[cy][cx] == '#':
                    continue
                elif grid[cy][cx] == '.':
                    # Need to push the line sideways. Start from empty, pull backwards.
                    curr_x = cx
                    while curr_x != nx:
                        grid[cy][curr_x] = grid[cy][curr_x - dx]
                        curr_x -= dx

                    # Finally move the robot
                    grid[ny][nx] = '@'
                    grid[ry][rx] = '.'
                    rx, ry = nx, ny

        # Vertical movement gets tricky because boxes can split in a pyramid cascade
        else:
            nx, ny = rx + dx, ry + dy
            if grid[ny][nx] == '#':
                continue
            elif grid[ny][nx] == '.':
                grid[ry][rx] = '.'
                rx, ry = nx, ny
                grid[ry][rx] = '@'
            elif grid[ny][nx] in ['[', ']']:
                seen = set()
                to_check = [(rx, ry)]  # the items that we want to push
                is_blocked = False

                # We need to collect all blocks pushed to move them all together sequentially
                i = 0
                while i < len(to_check):
                    curr_x, curr_y = to_check[i]
                    i += 1

                    check_x, check_y = curr_x + dx, curr_y + dy
                    if grid[check_y][check_x] == '#':
                        is_blocked = True
                        break

                    if grid[check_y][check_x] == '[':
                        if (check_x, check_y) not in seen:
                            seen.add((check_x, check_y))
                            to_check.append((check_x, check_y))
                        # Associated right bracket
                        if (check_x + 1, check_y) not in seen:
                            seen.add((check_x + 1, check_y))
                            to_check.append((check_x + 1, check_y))

                    elif grid[check_y][check_x] == ']':
                        if (check_x, check_y) not in seen:
                            seen.add((check_x, check_y))
                            to_check.append((check_x, check_y))
                        # Associated left bracket
                        if (check_x - 1, check_y) not in seen:
                            seen.add((check_x - 1, check_y))
                            to_check.append((check_x - 1, check_y))

                if is_blocked:
                    continue
                else:
                    # Not blocked! We move everything backward through the processed check queue
                    for px, py in reversed(to_check):
                        grid[py + dy][px + dx] = grid[py][px]
                        grid[py][px] = '.'

                    # End with adjusting the robot tracking variables directly
                    rx, ry = nx, ny

    # Compute GPS coordinates using distances to closest edge of box (left side of [)
    ans = 0
    for y, row in enumerate(grid):
        for x, cell in enumerate(row):
            if cell == '[':
                ans += 100 * y + x

    print(ans)


if __name__ == "__main__":
    solve()
