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

    # We use functools.cache for automatic memoization of the recursive function
    @cache
    def is_possible(design):
        # Base case: if the design is fully matched
        if not design:
            return True

        # Try matching all patterns at the start of the design
        for pattern in patterns:
            if design.startswith(pattern):
                # Recursively check the rest of the design
                if is_possible(design[len(pattern):]):
                    return True

        # No combination worked
        return False

    possible_count = 0

    # Designs start from line 3 (index 2), as line 2 (index 1) is blank
    for design in lines[2:]:
        design = design.strip()
        if not design:
            continue

        if is_possible(design):
            possible_count += 1

    print(f"Possible designs: {possible_count}")


if __name__ == "__main__":
    main()
