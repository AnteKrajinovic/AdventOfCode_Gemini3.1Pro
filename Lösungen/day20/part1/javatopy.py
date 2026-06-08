import sys
from collections import deque


def main():
    filename = "input.txt"
    try:
        with open(filename, "r") as f:
            grid = [line.strip() for line in f.readlines() if line.strip()]
    except FileNotFoundError:
        print(f"Error reading {filename}", file=sys.stderr)
        sys.exit(1)

    if not grid:
        return

    R = len(grid)
    C = len(grid[0])
    sr, sc = -1, -1

    # Find Start position
    for i in range(R):
        for j in range(C):
            if grid[i][j] == 'S':
                sr, sc = i, j
                break
        if sr != -1:
            break

    # BFS to find the time taken (distance) from start to all track points
    dist = [[-1 for _ in range(C)] for _ in range(R)]
    dist[sr][sc] = 0
    q = deque([(sr, sc)])

    directions = [(-1, 0), (1, 0), (0, -1), (0, 1)]

    while q:
        r, c = q.popleft()

        for dr, dc in directions:
            nr, nc = r + dr, c + dc

            if 0 <= nr < R and 0 <= nc < C and grid[nr][nc] != '#' and dist[nr][nc] == -1:
                dist[nr][nc] = dist[r][c] + 1
                q.append((nr, nc))

    count = 0
    min_save_target = 100

    # Loop over every position on the race track
    for r in range(R):
        for c in range(C):
            if dist[r][c] != -1:
                # Explore all valid cheat destinations (Manhattan distance <= 2)
                for dr_cheat in range(-2, 3):
                    for dc_cheat in range(-2, 3):
                        m_dist = abs(dr_cheat) + abs(dc_cheat)

                        # A valid cheat spans 1 or 2 picoseconds
                        if 0 < m_dist <= 2:
                            nr = r + dr_cheat
                            nc = c + dc_cheat

                            # Ensure destination is within bounds and is a normal track
                            if 0 <= nr < R and 0 <= nc < C and dist[nr][nc] != -1:
                                # Calculate time saved: path distance to end - original path distance - cheat duration
                                save = dist[nr][nc] - dist[r][c] - m_dist
                                if save >= min_save_target:
                                    count += 1

    print(f"Number of cheats saving at least 100 picoseconds: {count}")


if __name__ == "__main__":
    main()
