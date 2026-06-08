import sys

# Increase recursion depth just in case, though memoization strictly controls it
sys.setrecursionlimit(2000)


def solve():
    # Read from input.txt
    with open('input.txt', 'r') as f:
        lines = f.read().splitlines()

    # The first line contains the available patterns
    patterns = lines[0].split(', ')

    # After the blank line, the remaining lines are desired designs
    designs = lines[2:]

    def can_make(design, memo):
        if not design:
            return True

        if design in memo:
            return memo[design]

        for pattern in patterns:
            if design.startswith(pattern):
                if can_make(design[len(pattern):], memo):
                    memo[design] = True
                    return True

        memo[design] = False
        return False

    possible_count = 0
    for design in designs:
        memo = {}
        if can_make(design, memo):
            possible_count += 1

    print(f"Possible designs: {possible_count}")


if __name__ == "__main__":
    solve()
