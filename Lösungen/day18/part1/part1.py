from collections import deque


def solve():
    # Read the incoming byte positions
    with open("input.txt", "r") as f:
        lines = f.read().strip().split('\n')

    # Parse the first 1024 falling bytes
    corrupted = set()
    for i in range(1024):
        x, y = map(int, lines[i].split(','))
        corrupted.add((x, y))

    # Grid boundaries (0 to 70 inclusive)
    GRID_SIZE = 70

    # BFS to find the shortest path
    # Queue stores tuples of (x, y, steps)
    queue = deque([(0, 0, 0)])
    visited = set([(0, 0)])

    directions = [(0, 1), (1, 0), (0, -1), (-1, 0)]

    while queue:
        x, y, steps = queue.popleft()

        # Check if we reached the exit
        if x == GRID_SIZE and y == GRID_SIZE:
            return steps

        # Explore neighbors
        for dx, dy in directions:
            nx, ny = x + dx, y + dy

            # Check bounds and if the coordinate is safe and unvisited
            if 0 <= nx <= GRID_SIZE and 0 <= ny <= GRID_SIZE:
                if (nx, ny) not in corrupted and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny, steps + 1))

    return -1  # No path found


if __name__ == "__main__":
    min_steps = solve()
    print(f"Minimum steps needed to reach the exit: {min_steps}")
