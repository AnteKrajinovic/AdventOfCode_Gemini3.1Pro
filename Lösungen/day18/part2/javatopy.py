import os
from collections import deque


def solve():
    grid_size = 71

    # Path to the input file in your workspace
    file_path = os.path.join(os.path.dirname(__file__), 'input.txt')

    try:
        with open(file_path, 'r') as f:
            lines = [line.strip() for line in f if line.strip()]

        # Binary search to find the first byte that cuts off the path
        low = 0
        high = len(lines) - 1
        first_blocking_index = -1

        while low <= high:
            mid = low + (high - low) // 2

            # Check if we can reach the exit after 'mid + 1' bytes have fallen
            if can_reach_exit(lines, mid + 1, grid_size):
                # Path still exists, we need to drop more bytes
                low = mid + 1
            else:
                # Path is blocked, the blocking byte might be this one or earlier
                first_blocking_index = mid
                high = mid - 1

        if first_blocking_index != -1:
            # Print the exact coordinate string that caused the blockage
            print(lines[first_blocking_index])
        else:
            print("Path is never completely blocked.")

    except FileNotFoundError:
        print(f"Error reading input file: {file_path} was not found.")


def can_reach_exit(lines, bytes_to_simulate, grid_size):
    corrupted = set()

    # Simulate the falling bytes for the current check
    for i in range(bytes_to_simulate):
        x_str, y_str = lines[i].split(',')
        corrupted.add((int(x_str), int(y_str)))

    directions = [(0, -1), (0, 1), (-1, 0), (1, 0)]
    queue = deque([(0, 0)])
    visited = {(0, 0)}

    while queue:
        x, y = queue.popleft()

        # Reached the exit
        if x == grid_size - 1 and y == grid_size - 1:
            return True

        # Explore neighbors
        for dx, dy in directions:
            nx, ny = x + dx, y + dy

            if 0 <= nx < grid_size and 0 <= ny < grid_size:
                if (nx, ny) not in corrupted and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny))

    return False  # Path perfectly blocked


if __name__ == "__main__":
    solve()
