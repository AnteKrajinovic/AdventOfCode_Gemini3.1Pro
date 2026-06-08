import sys
from functools import cmp_to_key


def parse_input(data):
    rules = []
    updates = []

    # Read line by line to avoid varying newline (\n vs \r\n) issues
    for line in data.splitlines():
        line = line.strip()
        if not line:
            continue

        # If the line has a pipe, it's a rule
        if '|' in line:
            x, y = map(int, line.split('|'))
            rules.append((x, y))
        # If the line has a comma, it's an update sequence
        elif ',' in line:
            updates.append(list(map(int, line.split(','))))

    return rules, updates


def is_ordered(update, rules):
    # Map each page to its index in the current update
    positions = {page: i for i, page in enumerate(update)}
    for x, y in rules:
        if x in positions and y in positions:
            # If a rule X|Y exists, X must appear before Y
            if positions[x] > positions[y]:
                return False
    return True


def fix_update(update, rules):
    # Create a set of (x, y) tuples for fast O(1) lookup
    rules_set = set(rules)

    def compare(a, b):
        if (a, b) in rules_set:
            return -1  # a comes before b
        if (b, a) in rules_set:
            return 1  # b comes before a
        return 0      # no specific rule

    return sorted(update, key=cmp_to_key(compare))


def main():
    try:
        with open('input.txt', 'r') as f:
            data = f.read()
    except FileNotFoundError:
        print("Error: Could not find 'input.txt'.")
        return

    rules, updates = parse_input(data)

    total_middle_sum = 0
    for update in updates:
        # We only care about the incorrectly ordered updates for Part 2
        if not is_ordered(update, rules):
            # Sort the invalid update according to the rules
            fixed_update = fix_update(update, rules)

            # Find the middle element
            mid_index = len(fixed_update) // 2
            total_middle_sum += fixed_update[mid_index]

    print(
        f"Sum of middle page numbers of corrected updates: {total_middle_sum}")


if __name__ == '__main__':
    main()
