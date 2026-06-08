import sys


def main():
    left_list = []
    right_list = []

    print("Paste your input below (Press Ctrl+Z and then Enter to finish):")

    # Read all lines from standard input
    input_data = sys.stdin.read().strip().split('\n')

    for line in input_data:
        if not line.strip():
            continue
        # Split each line by whitespace and convert to integers
        parts = line.split()
        if len(parts) == 2:
            left_list.append(int(parts[0]))
            right_list.append(int(parts[1]))

    if len(left_list) != len(right_list):
        print("Error: The lists have different sizes!")
        return

    # 1. Sort both lists from smallest to largest
    left_list.sort()
    right_list.sort()

    # 2. Measure the distances between elements and calculate the sum
    # zip() pairs up the elements, and we sum the absolute differences
    total_distance = sum(abs(left - right)
                         for left, right in zip(left_list, right_list))

    print("Total distance:", total_distance)


if __name__ == "__main__":
    main()
