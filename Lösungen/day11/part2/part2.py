from collections import Counter


def process_stones(input_str, blinks):
    # Initialize a Counter with the starting stones
    stones = Counter(int(x) for x in input_str.strip().split())

    for _ in range(blinks):
        new_stones = Counter()

        for stone, count in stones.items():
            if stone == 0:
                # Rule 1: 0 becomes 1
                new_stones[1] += count
            else:
                stone_str = str(stone)
                if len(stone_str) % 2 == 0:
                    # Rule 2: Even number of digits, split in half
                    mid = len(stone_str) // 2
                    left = int(stone_str[:mid])
                    right = int(stone_str[mid:])

                    new_stones[left] += count
                    new_stones[right] += count
                else:
                    # Rule 3: Multiply by 2024
                    new_stones[stone * 2024] += count

        stones = new_stones

    return sum(stones.values())


if __name__ == '__main__':
    # Your puzzle input
    input_data = "814 1183689 0 1 766231 4091 93836 46"

    # Calculate for 75 blinks
    result = process_stones(input_data, 75)
    print(f"Number of stones after 75 blinks: {result}")
