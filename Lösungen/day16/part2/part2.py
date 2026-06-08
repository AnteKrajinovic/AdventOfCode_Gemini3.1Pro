import heapq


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

    # Track the minimum cost to reach any (r, c, direction) state
    dist = {}
    dist[(start[0], start[1], 0)] = 0

    # Predecessors logic to allow traceback
    preds = {}

    min_cost_end = float('inf')

    while pq:
        cost, r, c, d = heapq.heappop(pq)

        # If we already found a better path to this state, skip
        if cost > dist.get((r, c, d), float('inf')):
            continue

        if (r, c) == end:
            if cost < min_cost_end:
                min_cost_end = cost
            continue

        states_to_check = []

        # Action 1: Move forward
        nr = r + dr[d]
        nc = c + dc[d]
        if 0 <= nr < R and 0 <= nc < C and grid[nr][nc] != '#':
            states_to_check.append((cost + 1, nr, nc, d))

        # Action 2: Turn clockwise
        nd = (d + 1) % 4
        states_to_check.append((cost + 1000, r, c, nd))

        # Action 3: Turn counter-clockwise
        nd = (d - 1) % 4
        states_to_check.append((cost + 1000, r, c, nd))

        for ncost, nr, nc, nd in states_to_check:
            nstate = (nr, nc, nd)
            current_dist = dist.get(nstate, float('inf'))
            if ncost < current_dist:
                dist[nstate] = ncost
                preds[nstate] = [(r, c, d)]
                heapq.heappush(pq, (ncost, nr, nc, nd))
            elif ncost == current_dist:
                preds[nstate].append((r, c, d))

    best_tiles = set()
    states_to_visit = []

    for d in range(4):
        if dist.get((end[0], end[1], d), float('inf')) == min_cost_end:
            states_to_visit.append((end[0], end[1], d))

    visited_states = set(states_to_visit)

    # Backtrack using BFS
    while states_to_visit:
        r, c, d = states_to_visit.pop(0)
        best_tiles.add((r, c))

        for pr, pc, pd in preds.get((r, c, d), []):
            if (pr, pc, pd) not in visited_states:
                visited_states.add((pr, pc, pd))
                states_to_visit.append((pr, pc, pd))

    print(f"Tiles part of at least one best path: {len(best_tiles)}")


if __name__ == '__main__':
    solve()
