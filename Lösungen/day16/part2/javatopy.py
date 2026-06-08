import sys
import heapq
from collections import deque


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

    # Locate Start 'S' and End 'E'
    for r in range(rows):
        for c in range(cols):
            if grid[r][c] == 'S':
                start_r, start_c = r, c
            elif grid[r][c] == 'E':
                end_r, end_c = r, c

    # Directions: 0 = East, 1 = South, 2 = West, 3 = North
    dr = [0, 1, 0, -1]
    dc = [1, 0, -1, 0]

    # 1. Run Dijkstra's to populate shortest distances to all states
    pq = []
    # (score, row, col, direction)
    heapq.heappush(pq, (0, start_r, start_c, 0))

    dist = {}
    dist[(start_r, start_c, 0)] = 0

    while pq:
        curr_score, r, c, d = heapq.heappop(pq)

        if curr_score > dist.get((r, c, d), float('inf')):
            continue

        # Move forward
        nr = r + dr[d]
        nc = c + dc[d]
        if 0 <= nr < rows and 0 <= nc < cols and grid[nr][nc] != '#':
            if curr_score + 1 < dist.get((nr, nc, d), float('inf')):
                dist[(nr, nc, d)] = curr_score + 1
                heapq.heappush(pq, (curr_score + 1, nr, nc, d))

        # Turn clockwise (right)
        ndir_right = (d + 1) % 4
        if curr_score + 1000 < dist.get((r, c, ndir_right), float('inf')):
            dist[(r, c, ndir_right)] = curr_score + 1000
            heapq.heappush(pq, (curr_score + 1000, r, c, ndir_right))

        # Turn counterclockwise (left)
        ndir_left = (d + 3) % 4
        if curr_score + 1000 < dist.get((r, c, ndir_left), float('inf')):
            dist[(r, c, ndir_left)] = curr_score + 1000
            heapq.heappush(pq, (curr_score + 1000, r, c, ndir_left))

    # Find the absolute lowest score to reach E in any direction
    min_score = float('inf')
    for d in range(4):
        min_score = min(min_score, dist.get((end_r, end_c, d), float('inf')))

    if min_score == float('inf'):
        print("No path found.")
        return

    print(f"The lowest possible score is: {min_score}")

    # 2. Backtrack from the end states that achieved the minimum score
    queue = deque()
    visited_states = set()

    for d in range(4):
        if dist.get((end_r, end_c, d)) == min_score:
            state = (end_r, end_c, d)
            queue.append(state)
            visited_states.add(state)

    best_path_tiles = set()

    while queue:
        r, c, d = queue.popleft()

        # Add the coordinates of the tile to our unique set
        best_path_tiles.add((r, c))

        current_score = dist[(r, c, d)]

        # Check if we arrived here by moving forward
        # Reversing a forward move means taking a step backwards relative to the facing direction
        prev_r = r - dr[d]
        prev_c = c - dc[d]
        if 0 <= prev_r < rows and 0 <= prev_c < cols:
            if dist.get((prev_r, prev_c, d)) == current_score - 1:
                prev_state = (prev_r, prev_c, d)
                if prev_state not in visited_states:
                    visited_states.add(prev_state)
                    queue.append(prev_state)

        # Check if we arrived here by turning (which would cost 1000)
        prev_dir_right = (d + 1) % 4
        if dist.get((r, c, prev_dir_right)) == current_score - 1000:
            prev_state = (r, c, prev_dir_right)
            if prev_state not in visited_states:
                visited_states.add(prev_state)
                queue.append(prev_state)

        prev_dir_left = (d + 3) % 4
        if dist.get((r, c, prev_dir_left)) == current_score - 1000:
            prev_state = (r, c, prev_dir_left)
            if prev_state not in visited_states:
                visited_states.add(prev_state)
                queue.append(prev_state)

    print(f"Tiles part of at least one best path: {len(best_path_tiles)}")


if __name__ == "__main__":
    main()
