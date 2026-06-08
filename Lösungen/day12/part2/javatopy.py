import os
from collections import deque


def is_same(grid, r, c, plant_type):
    if r < 0 or r >= len(grid) or c < 0 or c >= len(grid[0]):
        return False
    return grid[r][c] == plant_type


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
                corners = 0  # Number of corners == Number of sides

                # Start finding region via BFS
                queue = deque()
                queue.append((r, c))
                visited[r][c] = True

                while queue:
                    cr, cc = queue.popleft()
                    area += 1

                    # Check neighbors for corner detection
                    t = is_same(grid, cr - 1, cc, plant_type)      # Top
                    b = is_same(grid, cr + 1, cc, plant_type)      # Bottom
                    l = is_same(grid, cr, cc - 1, plant_type)      # Left
                    r_side = is_same(grid, cr, cc + 1, plant_type)  # Right

                    tl = is_same(grid, cr - 1, cc - 1, plant_type)  # Top-Left
                    tr = is_same(grid, cr - 1, cc + 1, plant_type)  # Top-Right
                    bl = is_same(grid, cr + 1, cc - 1,
                                 plant_type)  # Bottom-Left
                    br = is_same(grid, cr + 1, cc + 1,
                                 plant_type)  # Bottom-Right

                    # Convex corners
                    if not t and not l:
                        corners += 1
                    if not t and not r_side:
                        corners += 1
                    if not b and not l:
                        corners += 1
                    if not b and not r_side:
                        corners += 1

                    # Concave corners
                    if t and l and not tl:
                        corners += 1
                    if t and r_side and not tr:
                        corners += 1
                    if b and l and not bl:
                        corners += 1
                    if b and r_side and not br:
                        corners += 1

                    # Add neighbors to BFS queue
                    for i in range(4):
                        nr = cr + dr[i]
                        nc = cc + dc[i]

                        # Check if neighbor is within bounds
                        if 0 <= nr < rows and 0 <= nc < cols:
                            if grid[nr][nc] == plant_type and not visited[nr][nc]:
                                visited[nr][nc] = True
                                queue.append((nr, nc))

                # The number of straight sections of fence is identical to the number of corners
                # Calculate final price for this region and add to total
                total_price += area * corners

    print(f"Total Price (with Bulk Discount): {total_price}")


if __name__ == "__main__":
    main()
