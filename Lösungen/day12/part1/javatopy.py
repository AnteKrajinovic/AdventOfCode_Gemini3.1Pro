import os
from collections import deque


def main():
    # Construct the path to input.txt in the same directory as this script
    script_dir = os.path.dirname(os.path.abspath(__file__))
    input_path = os.path.join(script_dir, 'input.txt')

    try:
        with open(input_path, 'r') as f:
            lines = [line.strip() for line in f if line.strip()]
    except FileNotFoundError:
        print("input.txt not found. Please ensure it's in the same directory.")
        return

    if not lines:
        return

    rows = len(lines)
    cols = len(lines[0])
    grid = [list(line) for line in lines]

    visited = [[False] * cols for _ in range(rows)]
    total_price = 0

    # Directions for Up, Down, Left, Right
    dr = [-1, 1, 0, 0]
    dc = [0, 0, -1, 1]

    for r in range(rows):
        for c in range(cols):
            if not visited[r][c]:
                plant_type = grid[r][c]
                area = 0
                perimeter = 0

                # Start finding region via BFS
                queue = deque()
                queue.append((r, c))
                visited[r][c] = True

                while queue:
                    curr_r, curr_c = queue.popleft()
                    area += 1

                    for i in range(4):
                        nr = curr_r + dr[i]
                        nc = curr_c + dc[i]

                        # Check if neighbor is within bounds
                        if 0 <= nr < rows and 0 <= nc < cols:
                            if grid[nr][nc] == plant_type:
                                if not visited[nr][nc]:
                                    visited[nr][nc] = True
                                    queue.append((nr, nc))
                            else:
                                # Neighbor is a different plant type => forms a perimeter edge
                                perimeter += 1
                        else:
                            # Out of bounds => forms a perimeter edge
                            perimeter += 1

                # Calculate final price for this region and add to total
                total_price += area * perimeter

    print(f"Total Price: {total_price}")


if __name__ == "__main__":
    main()
