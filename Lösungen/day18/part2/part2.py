from collections import deque


def has_path(corrupted):
    GRID_SIZE = 70
    queue = deque([(0, 0)])
    visited = set([(0, 0)])
    directions = [(0, 1), (1, 0), (0, -1), (-1, 0)]

    while queue:
        x, y = queue.popleft()

        if x == GRID_SIZE and y == GRID_SIZE:
            return True

        for dx, dy in directions:
            nx, ny = x + dx, y + dy
            if 0 <= nx <= GRID_SIZE and 0 <= ny <= GRID_SIZE:
                if (nx, ny) not in corrupted and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny))

    return False


def solve():
    with open("input.txt", "r") as f:
        lines = f.read().strip().split('\n')

    # Parse all falling bytes
    bytes_list = []
    for line in lines:
        if not line:
            continue
        x, y = map(int, line.split(','))
        bytes_list.append((x, y))

    # Binary search to find the cutoff point
    # We know from Part 1 that the first 1024 bytes leave a valid path
    low = 1024
    high = len(bytes_list) - 1

    while low <= high:
        mid = (low + high) // 2

        # Check if there is a path after 'mid' number of bytes have fallen
        corrupted = set(bytes_list[:mid])

        if has_path(corrupted):
            low = mid + 1  # Path still exists, try adding more bytes
        else:
            high = mid - 1  # Path is blocked, try with fewer bytes

    # 'high' holds the maximum number of bytes that still allow a successful path.
    # The byte that blocks it is the very next one, which lives at index 'high'.
    blocking_byte = bytes_list[high]
    return f"{blocking_byte[0]},{blocking_byte[1]}"


if __name__ == "__main__":
    result = solve()
    print(f"Coordinates of the first blocking byte: {result}")
