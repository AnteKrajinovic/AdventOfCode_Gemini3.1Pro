import sys


def main():
    try:
        with open('input.txt', 'r') as f:
            # Read all text and split by double newlines to get each lock/key block
            blocks = f.read().strip().split('\n\n')
    except FileNotFoundError:
        print("Error: input.txt not found.")
        sys.exit(1)

    locks = []
    keys = []

    for block_text in blocks:
        lines = block_text.split('\n')
        if not lines:
            continue

        # Calculate heights for each of the 5 columns
        heights = [0] * 5
        for line in lines:
            for col in range(5):
                if line[col] == '#':
                    heights[col] += 1

        # Subtract 1 because the base/top row doesn't count towards the actual pin height
        heights = [h - 1 for h in heights]

        # A lock has the top row completely filled.
        if lines[0] == "#####":
            locks.append(heights)
        else:
            keys.append(heights)

    # Count valid lock/key pairs
    valid_pairs = 0
    for lock in locks:
        for key in keys:
            # Check if all columns fit without overlapping
            if all(lock[i] + key[i] <= 5 for i in range(5)):
                valid_pairs += 1

    print(f"Unique lock/key pairs that fit together: {valid_pairs}")


if __name__ == "__main__":
    main()
