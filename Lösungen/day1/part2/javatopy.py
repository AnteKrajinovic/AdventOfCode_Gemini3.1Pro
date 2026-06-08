import sys
from collections import Counter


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

    # Using Counter to automatically create a dictionary of {number: frequency}
    right_counts = Counter(right_list)

    # Calculate the similarity score
    # We multiply the number by its frequency in the right list (defaults to 0 if not found)
    similarity_score = sum(num * right_counts.get(num, 0) for num in left_list)

    print("Similarity score:", similarity_score)


if __name__ == "__main__":
    main()
