def solve():
    with open('input.txt', 'r') as f:
        grid = f.read().splitlines()

    if not grid:
        return

    rows = len(grid)
    cols = len(grid[0])
    visited = [[False] * cols for _ in range(rows)]

    total_price = 0

    for r in range(rows):
        for c in range(cols):
            if not visited[r][c]:
                # Start a new region
                plant_type = grid[r][c]
                area = 0
                perimeter = 0

                # Perform DFS to explore the entire region
                stack = [(r, c)]
                visited[r][c] = True

                while stack:
                    curr_r, curr_c = stack.pop()
                    area += 1

                    # Check 4 neighbors (up, down, left, right)
                    for dr, dc in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                        nr, nc = curr_r + dr, curr_c + dc

                        # Within bounds
                        if 0 <= nr < rows and 0 <= nc < cols:
                            if grid[nr][nc] == plant_type:
                                if not visited[nr][nc]:
                                    visited[nr][nc] = True
                                    stack.append((nr, nc))
                            else:
                                # Neighbor is a different plant -> adds 1 to perimeter
                                perimeter += 1
                        else:
                            # Out of bounds -> boundary of the map -> adds 1 to perimeter
                            perimeter += 1

                total_price += area * perimeter

    print(f"Total price of fencing all regions: {total_price}")


if __name__ == "__main__":
    solve()
