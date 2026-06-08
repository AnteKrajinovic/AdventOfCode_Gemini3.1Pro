import sys

# Increase recursion depth just in case
sys.setrecursionlimit(2000)


def solve():
    # Read from input.txt
    with open('input.txt', 'r') as f:
        lines = f.read().splitlines()

    # Parse available patterns and desired designs
    patterns = lines[0].split(', ')
    designs = lines[2:]

    # We can use a single memoization dictionary for all designs.
    # This makes it even faster because suffixes might overlap between different designs.
    memo = {}

    def count_ways(design):
        # Base case: 1 way to make an empty string (use no towels)
        if not design:
            return 1

        # If we've already calculated the number of ways for this substring, return it
        if design in memo:
            return memo[design]

        ways = 0
        # Try all patterns to see if they can be a valid prefix
        for pattern in patterns:
            if design.startswith(pattern):
                # Add up the number of ways to form the rest of the string
                ways += count_ways(design[len(pattern):])

        # Cache the result before returning
        memo[design] = ways
        return ways

    total_ways = 0
    for design in designs:
        if design:  # make sure line is not empty
            total_ways += count_ways(design)

    print(f"Total different ways: {total_ways}")


if __name__ == "__main__":
    solve()
