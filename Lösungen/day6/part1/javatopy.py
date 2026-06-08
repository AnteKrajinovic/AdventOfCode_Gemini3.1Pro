import sys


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

    r, c = -1, -1
    direction = 0  # 0=up, 1=right, 2=down, 3=left

    # Find the guard's starting position and direction
    found = False
    for i in range(rows):
        for j in range(cols):
            ch = lines[i][j]
            if ch == '^':
                r, c, direction = i, j, 0
                found = True
                break
            elif ch == '>':
                r, c, direction = i, j, 1
                found = True
                break
            elif ch == 'v':
                r, c, direction = i, j, 2
                found = True
                break
            elif ch == '<':
                r, c, direction = i, j, 3
                found = True
                break
        if found:
            break

    if not found:
        print("Guard not found.")
        return

    visited = set()
    visited.add((r, c))

    dr = [-1, 0, 1, 0]
    dc = [0, 1, 0, -1]

    while True:
        nr = r + dr[direction]
        nc = c + dc[direction]

        # Check if the guard leaves the map
        if nr < 0 or nr >= rows or nc < 0 or nc >= cols:
            break

        # If there's an obstacle, turn right 90 degrees
        if lines[nr][nc] == '#':
            direction = (direction + 1) % 4
        else:
            # Otherwise, move forward
            r, c = nr, nc
            visited.add((r, c))

    print(f"Distinct positions visited: {len(visited)}")


if __name__ == "__main__":
    main()
