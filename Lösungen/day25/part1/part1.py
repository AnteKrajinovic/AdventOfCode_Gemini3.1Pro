def solve(file_path='input.txt'):
    with open(file_path, 'r') as f:
        content = f.read().strip()

    # Split the input file by empty lines to get each schematic
    blocks = content.split('\n\n')

    locks = []
    keys = []

    for block in blocks:
        lines = block.strip().split('\n')
        if not lines:
            continue

        # A schematic is a lock if the top row is completely filled
        is_lock = (lines[0] == '#####')

        heights = []
        for col in range(5):
            h = 0
            # Check the 5 middle rows to calculate the pin/shape height
            for row in range(1, 6):
                if lines[row][col] == '#':
                    h += 1
            heights.append(h)

        if is_lock:
            locks.append(heights)
        else:
            keys.append(heights)

    # Count how many lock/key pairs fit together
    fit_count = 0
    for lock in locks:
        for key in keys:
            # A key and lock fit if the sum of their heights in every column is <= 5
            if all(lock[i] + key[i] <= 5 for i in range(5)):
                fit_count += 1

    print(f"Number of unique lock/key pairs that fit: {fit_count}")


if __name__ == '__main__':
    solve()
