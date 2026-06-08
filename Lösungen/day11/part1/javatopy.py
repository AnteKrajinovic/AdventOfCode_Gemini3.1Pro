from collections import defaultdict


def solve():
    # Your provided puzzle input
    input_str = "814 1183689 0 1 766231 4091 93836 46"

    # To read from an input.txt file instead, uncomment the lines below:
    # with open("input.txt", "r") as f:
    #     input_str = f.read().strip()

    # Dictionary to keep track of how many of each stone we have
    counts = defaultdict(int)

    # Parse the initial stones into our frequency map
    for s in input_str.split():
        counts[int(s)] += 1

    blinks = 25

    # Process each blink
    for _ in range(blinks):
        next_counts = defaultdict(int)

        for stone, count in counts.items():
            if stone == 0:
                # Rule 1: 0 becomes 1
                next_counts[1] += count
            else:
                str_stone = str(stone)
                length = len(str_stone)

                if length % 2 == 0:
                    # Rule 2: Even number of digits splits into two stones
                    mid = length // 2
                    left = int(str_stone[:mid])
                    right = int(str_stone[mid:])

                    # int() automatically handles leading zeros correctly (e.g. "00" -> 0)
                    next_counts[left] += count
                    next_counts[right] += count
                else:
                    # Rule 3: Multiply by 2024
                    new_num = stone * 2024
                    next_counts[new_num] += count

        # Move to the next generation
        counts = next_counts

    # Sum up the total count of all stones
    total_stones = sum(counts.values())
    print(f"Total stones after {blinks} blinks: {total_stones}")


if __name__ == "__main__":
    solve()
