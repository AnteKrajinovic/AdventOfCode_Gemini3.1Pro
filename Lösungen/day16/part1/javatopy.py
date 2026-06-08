import heapq
import sys


def main():
    grid = []
    try:
        with open("input.txt", "r") as f:
            for line in f:
                if line.strip():
                    grid.append(line.strip())
    except FileNotFoundError:
        print("Error reading the file: input.txt not found", file=sys.stderr)
        return

    rows = len(grid)
    cols = len(grid[0])

    start_r = start_c = -1
    end_r = end_c = -1

    # Locate Start 'S' and End 'E' points
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == 'S':
                start_r, start_c = r, c
            elif grid[r][c] == 'E':
                end_r, end_c = r, c

    # Directions: 0 = East, 1 = South, 2 = West, 3 = North
    dr = [0, 1, 0, -1]
    dc = [1, 0, -1, 0]

    # Priority Queue stores tuples of: (score, row, col, direction)
    pq = []
    heapq.heappush(pq, (0, start_r, start_c, 0))

    # Distance dictionary to keep track of lowest scores for each (r, c, dir)
    dist = {}
    dist[(start_r, start_c, 0)] = 0

    while pq:
        curr_score, r, c, d = heapq.heappop(pq)

        # Reached the end tile
        if r == end_r and c == end_c:
            print(f"The lowest possible score is: {curr_score}")
            return

        # Ignore outdated queue items with a worse score than currently recorded
        if curr_score > dist.get((r, c, d), float('inf')):
            continue

        # 1. Move forward (Cost: +1)
        nr = r + dr[d]
        nc = c + dc[d]
        if 0 <= nr < rows and 0 <= nc < cols and grid[nr][nc] != '#':
            if curr_score + 1 < dist.get((nr, nc, d), float('inf')):
                dist[(nr, nc, d)] = curr_score + 1
                heapq.heappush(pq, (curr_score + 1, nr, nc, d))

        # 2. Rotate clockwise 90 degrees (Cost: +1000)
        ndir_right = (d + 1) % 4
        if curr_score + 1000 < dist.get((r, c, ndir_right), float('inf')):
            dist[(r, c, ndir_right)] = curr_score + 1000
            heapq.heappush(pq, (curr_score + 1000, r, c, ndir_right))

        # 3. Rotate counterclockwise 90 degrees (Cost: +1000)
        ndir_left = (d + 3) % 4
        if curr_score + 1000 < dist.get((r, c, ndir_left), float('inf')):
            dist[(r, c, ndir_left)] = curr_score + 1000
            heapq.heappush(pq, (curr_score + 1000, r, c, ndir_left))

    print("No path found.")


if __name__ == "__main__":
    main()
