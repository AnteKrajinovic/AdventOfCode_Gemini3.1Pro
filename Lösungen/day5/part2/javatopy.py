import sys
import os


def main():
    filename = "input.txt"

    if not os.path.exists(filename):
        print(
            f"Error reading the input file. Make sure '{filename}' exists in the running directory.", file=sys.stderr)
        return

    with open(filename, 'r') as file:
        lines = [line.strip() for line in file.readlines()]

    rules = set()
    updates = []
    is_parsing_rules = True

    # Parse inputs into rules and print updates
    for line in lines:
        if not line:
            is_parsing_rules = False
            continue

        if is_parsing_rules:
            rules.add(line)
        else:
            parts = line.split(",")
            updates.append([int(p) for p in parts])

    middle_page_sum = 0

    for update in updates:
        # Check if the current update is in the correct order
        is_valid = True
        n = len(update)
        for i in range(n):
            for j in range(i + 1, n):
                a = update[i]
                b = update[j]
                # If there is a rule that 'b' should be printed before 'a', it's invalid
                if f"{b}|{a}" in rules:
                    is_valid = False
                    break
            if not is_valid:
                break

        # If it is NOT in the correct order, we fix it and find the middle page
        if not is_valid:
            fixed_update = list(update)

            # We can restore the right order using a simple Bubble Sort algorithm
            # swapping adjacent elements if they break a page ordering rule
            changed = True
            while changed:
                changed = False
                for i in range(len(fixed_update) - 1):
                    a = fixed_update[i]
                    b = fixed_update[i + 1]

                    # If 'b' is required to be placed before 'a', swap them
                    if f"{b}|{a}" in rules:
                        fixed_update[i], fixed_update[i + 1] = b, a
                        changed = True

            # After successfully sorting, find the middle element
            middle_index = len(fixed_update) // 2
            middle_page_sum += fixed_update[middle_index]

    print(f"Part 2 Result: {middle_page_sum}")


if __name__ == "__main__":
    main()
