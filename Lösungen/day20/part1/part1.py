import collections

with open('input.txt') as f:
    grid = [list(line.strip()) for line in f if line.strip()]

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

# Because there is a single path, we can just do BFS to find the distance along the track
distances = {}
queue = collections.deque([(start[0], start[1], 0)])
distances[start] = 0

while queue:
    r, c, d = queue.popleft()
    for dr, dc in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
        nr, nc = r + dr, c + dc
        if 0 <= nr < R and 0 <= nc < C and grid[nr][nc] != '#':
            if (nr, nc) not in distances:
                distances[(nr, nc)] = d + 1
                queue.append((nr, nc, d + 1))

# Cheats consist of moving through the map with collision disabled for 2 picoseconds.
# Specifically, we start at a valid track point, move 2 steps (Manhattan distance == 2)
# and end up on another valid track point.
count = 0

# Possible relative coordinates for a manhattan distance of exactly 2
cheat_offsets = [
    (-2, 0), (2, 0), (0, -2), (0, 2),  # 2 steps in a straight line
    (-1, -1), (-1, 1), (1, -1), (1, 1)  # 1 step in each axis (diagonal)
]

for (r, c), dist_start in distances.items():
    for dr, dc in cheat_offsets:
        nr, nc = r + dr, c + dc
        if (nr, nc) in distances:
            dist_end = distances[(nr, nc)]
            # Time saved calculates the difference between current normal distance vs cheat distance
            # The cheat takes exactly 2 picoseconds
            saved = dist_end - dist_start - 2
            if saved >= 100:
                count += 1

print(f"Cheats saving at least 100 picoseconds: {count}")
