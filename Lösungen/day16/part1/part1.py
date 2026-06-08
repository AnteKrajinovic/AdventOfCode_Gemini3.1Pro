import heapq
import sys


def solve():
    with open('input.txt', 'r') as f:
        grid = [line.strip() for line in f if line.strip()]

    R = len(grid)
    C = len(grid[0])

    start = None
    end = None

    for r in range(R):
        for c in range(C):
            if grid[r][c] == 'S':
                start = (r, c)
            elif grid[r][c] == 'E':
                end = (r, c)

    # Directions list represents: 0: East, 1: South, 2: West, 3: North
    dr = [0, 1, 0, -1]
    dc = [1, 0, -1, 0]

    # Priority Queue elements: (cost, r, c, direction)
    pq = [(0, start[0], start[1], 0)]
    visited = set()

    while pq:
        cost, r, c, d = heapq.heappop(pq)

        if (r, c, d) in visited:
            continue
        visited.add((r, c, d))

        if (r, c) == end:
            print(f"The lowest possible score is: {cost}")
            return

        # Action 1: Move forward
        nr = r + dr[d]
        nc = c + dc[d]
        if 0 <= nr < R and 0 <= nc < C and grid[nr][nc] != '#':
            if (nr, nc, d) not in visited:
                heapq.heappush(pq, (cost + 1, nr, nc, d))

        # Action 2: Turn clockwise
        nd = (d + 1) % 4
        if (r, c, nd) not in visited:
            heapq.heappush(pq, (cost + 1000, r, c, nd))

        # Action 3: Turn counter-clockwise
        nd = (d - 1) % 4
        if (r, c, nd) not in visited:
            heapq.heappush(pq, (cost + 1000, r, c, nd))


if __name__ == '__main__':
    solve()
