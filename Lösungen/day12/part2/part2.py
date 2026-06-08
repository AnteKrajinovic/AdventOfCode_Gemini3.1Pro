import os
from collections import deque


def solve():
    # Make sure we read from the same directory as the script
    script_dir = os.path.dirname(os.path.abspath(
        __file__)) if '__file__' in globals() else '.'
    input_path = os.path.join(script_dir, 'input.txt')

    try:
        with open(input_path, 'r', encoding='utf-8') as f:
            grid = [list(line.strip())
                    for line in f.readlines() if line.strip()]
    except FileNotFoundError:
        # Fallback if run from a different working directory
        try:
            with open('input.txt', 'r', encoding='utf-8') as f:
                grid = [list(line.strip())
                        for line in f.readlines() if line.strip()]
        except FileNotFoundError:
            print("Error: input.txt not found. Please place it in the same directory.")
            return

    R = len(grid)
    C = len(grid[0])
    visited = [[False] * C for _ in range(R)]

    total_price = 0

    for r in range(R):
        for c in range(C):
            if not visited[r][c]:
                plant_type = grid[r][c]
                region = set()

                # BFS to find the entire region
                q = deque([(r, c)])
                visited[r][c] = True
                region.add((r, c))

                while q:
                    curr_r, curr_c = q.popleft()

                    for dr, dc in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                        nr, nc = curr_r + dr, curr_c + dc
                        if 0 <= nr < R and 0 <= nc < C and not visited[nr][nc] and grid[nr][nc] == plant_type:
                            visited[nr][nc] = True
                            region.add((nr, nc))
                            q.append((nr, nc))

                area = len(region)
                corners = 0

                # Determine bounding box for the region to check intersections
                min_r = min(cell[0] for cell in region)
                max_r = max(cell[0] for cell in region)
                min_c = min(cell[1] for cell in region)
                max_c = max(cell[1] for cell in region)

                # Check all 2x2 grid intersections surrounding the cells in the region
                # An intersection at (ir, ic) is the point between cells:
                # (ir-1, ic-1), (ir-1, ic), (ir, ic-1), and (ir, ic)
                for ir in range(min_r, max_r + 2):
                    for ic in range(min_c, max_c + 2):

                        top_left = (ir - 1, ic - 1) in region
                        top_right = (ir - 1, ic) in region
                        bottom_left = (ir, ic - 1) in region
                        bottom_right = (ir, ic) in region

                        # Count how many of the 4 surrounding cells are in the region
                        count = sum(
                            [top_left, top_right, bottom_left, bottom_right])

                        # Note: The number of sides of a polygon is always equal to its number of corners.
                        if count == 1 or count == 3:
                            # Standard exterior (1) or interior (3) corner
                            corners += 1
                        elif count == 2:
                            # If exactly 2 are in the region, it's a corner only if they are diagonal
                            # (meaning two separate boundaries are touching at this exact point)
                            if (top_left and bottom_right) or (top_right and bottom_left):
                                corners += 2

                # Calculate final price for this region: area * sides (corners)
                total_price += area * corners

    print(f"Total price of fencing all regions (bulk discount): {total_price}")


if __name__ == '__main__':
    solve()
