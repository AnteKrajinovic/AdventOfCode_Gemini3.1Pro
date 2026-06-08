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

# Compute the distance along the track (shortest path without cheating)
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

count = 0

# Generate all relative coordinates within a Manhattan distance of 20
max_cheat_time = 20
cheat_offsets = []
for dr in range(-max_cheat_time, max_cheat_time + 1):
    for dc in range(-max_cheat_time, max_cheat_time + 1):
        manhattan = abs(dr) + abs(dc)
        # We only care about cheats that take between 2 and 20 steps
        # Cheats of length 0 or 1 don't let us pass through walls
        if 2 <= manhattan <= max_cheat_time:
            cheat_offsets.append((dr, dc, manhattan))

for (r, c), dist_start in distances.items():
    for dr, dc, manhattan in cheat_offsets:
        nr, nc = r + dr, c + dc
        if (nr, nc) in distances:
            dist_end = distances[(nr, nc)]
            # We calculate time saved.
            # dist_end is the distance from start to the end of the cheat
            # dist_start is the distance from start to the beginning of the cheat
            # manhattan is the time taken to perform the cheat itself
            saved = dist_end - dist_start - manhattan
            if saved >= 100:
                count += 1

print(f"Cheats saving at least 100 picoseconds: {count}")
