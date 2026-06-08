def solve(input_text):
    rules = []
    updates = []

    # Process line by line, bypassing any need for a blank line
    for line in input_text.splitlines():
        line = line.strip()
        if not line:
            continue

        # If the line has a '|', it's a rule
        if '|' in line:
            x, y = map(int, line.split('|'))
            rules.append((x, y))
        # Otherwise, if it has a comma, it's an update
        elif ',' in line:
            updates.append(list(map(int, line.split(','))))

    total_middle_sum = 0

    # Check each update against all rules
    for update in updates:
        is_valid = True
        for x, y in rules:
            # If both pages are in the update, x must appear before y
            if x in update and y in update:
                if update.index(x) > update.index(y):
                    is_valid = False
                    break

        # If the update didn't violate any rules, add its middle page number
        if is_valid:
            middle_index = len(update) // 2
            total_middle_sum += update[middle_index]

    return total_middle_sum


if __name__ == '__main__':
    with open('input.txt', 'r') as file:
        answer = solve(file.read())
        print(f"The sum of the middle page numbers is: {answer}")
