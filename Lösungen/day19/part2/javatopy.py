import os
from functools import cache


def main():
    try:
        # Read from input.txt in the same directory
        with open("input.txt", "r") as file:
            lines = file.read().splitlines()
    except FileNotFoundError:
        print("Could not find input.txt")
        return

    if not lines:
        return

    # First line contains the available towel patterns
    patterns = lines[0].split(", ")

    # Use functools.cache for automatic memoization of the recursive counts
    @cache
    def count_ways(design):
        # Base case: 1 valid way to arrange an empty design (all parts matched)
        if not design:
            return 1

        ways_count = 0

        # Calculate possible combinations by matching valid patterns
        for pattern in patterns:
            if design.startswith(pattern):
                # Recursively check combinations for the remainder of the design
                ways_count += count_ways(design[len(pattern):])

        return ways_count

    total_ways = 0

    # Designs start from line 3 (index 2), as line 2 (index 1) is blank
    for design in lines[2:]:
        design = design.strip()
        if not design:
            continue

        total_ways += count_ways(design)

    print(f"Total ways to make all designs: {total_ways}")


if __name__ == "__main__":
    main()
