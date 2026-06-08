def is_safe(levels):
    if len(levels) < 2:
        return True

    increasing = levels[1] > levels[0]

    for i in range(len(levels) - 1):
        diff = levels[i + 1] - levels[i]

        if increasing:
            # To be safe when increasing, diff must be 1, 2, or 3
            if diff < 1 or diff > 3:
                return False
        else:
            # To be safe when decreasing, diff must be -1, -2, or -3
            if diff > -1 or diff < -3:
                return False

    return True


def is_safe_with_dampener(levels):
    # First check: is it already safe?
    if is_safe(levels):
        return True

    # Second check: Problem dampener - try removing one level at a time
    for i in range(len(levels)):
        # Create a new list without the element at index i
        modified_levels = levels[:i] + levels[i+1:]

        if is_safe(modified_levels):
            return True

    # Unsafe even with removing one level
    return False


def main():
    safe_count = 0

    try:
        # Read from input.txt file
        with open("input.txt", "r") as file:
            for line in file:
                line = line.strip()
                if not line:
                    continue

                # Convert string values to integers
                levels = list(map(int, line.split()))

                if is_safe_with_dampener(levels):
                    safe_count += 1

        print(f"Safe reports with Problem Dampener: {safe_count}")

    except FileNotFoundError:
        print("Error: input.txt file not found. Please ensure the file exists in the correct directory.")


if __name__ == "__main__":
    main()
