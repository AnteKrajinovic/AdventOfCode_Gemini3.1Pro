import os
from collections import deque


def solve():
    grid_size = 71
    corrupted = set()

    # Path to the input file in your workspace
    # os.path.dirname(__file__) gets the directory of the current script
    file_path = os.path.join(os.path.dirname(__file__), 'input.txt')

    try:
        with open(file_path, 'r') as f:
            lines = [line.strip() for line in f if line.strip()]

        # Simulate the first 1024 bytes falling
        bytes_to_simulate = min(1024, len(lines))
        for i in range(bytes_to_simulate):
            x_str, y_str = lines[i].split(',')
            corrupted.add((int(x_str), int(y_str)))

    except FileNotFoundError:
        print(f"Error reading input file: {file_path} was not found.")
        return

    # BFS to find the shortest path
    min_steps = find_shortest_path(corrupted, grid_size)

    if min_steps != -1:
        print(f"Minimum number of steps: {min_steps}")
    else:
        print("No path found to the exit.")


def find_shortest_path(corrupted, grid_size):
    # directions: up, down, left, right
    directions = [(0, -1), (0, 1), (-1, 0), (1, 0)]

    # queue stores tuples of (x, y, steps)
    queue = deque([(0, 0, 0)])
    visited = {(0, 0)}

    while queue:
        x, y, steps = queue.popleft()

        # Reached the exit at bottom-right corner
        if x == grid_size - 1 and y == grid_size - 1:
            return steps

        # Explore neighbors
        for dx, dy in directions:
            nx, ny = x + dx, y + dy

            # Check boundaries, corruption, and if already visited
            if 0 <= nx < grid_size and 0 <= ny < grid_size:
                if (nx, ny) not in corrupted and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny, steps + 1))

    return -1  # No path found


if __name__ == "__main__":
    solve()
