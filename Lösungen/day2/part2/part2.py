def is_safe(report):
    """
    Checks if a report is safe based on the original strict rules.
    """
    diffs = [report[i+1] - report[i] for i in range(len(report)-1)]

    is_increasing = all(d > 0 for d in diffs)
    is_decreasing = all(d < 0 for d in diffs)
    valid_diffs = all(1 <= abs(d) <= 3 for d in diffs)

    return (is_increasing or is_decreasing) and valid_diffs


def is_safe_with_dampener(report):
    """
    Checks if a report is safe, either strictly or by removing a single level.
    """
    # First, check if it's already safe without removing any levels
    if is_safe(report):
        return True

    # If not safe, try removing each level one by one
    for i in range(len(report)):
        # Create a new list excluding the current element at index i
        modified_report = report[:i] + report[i+1:]

        # If any of these modified reports is safe, the original report is safe via the dampener
        if is_safe(modified_report):
            return True

    # If we've tried removing every single element and it's still unsafe, it's truly unsafe
    return False


def main():
    safe_count = 0

    try:
        with open("input.txt", "r") as file:
            for line in file:
                line = line.strip()
                if not line:
                    continue

                levels = list(map(int, line.split()))

                if is_safe_with_dampener(levels):
                    safe_count += 1

        print(f"Number of safe reports with Problem Dampener: {safe_count}")

    except FileNotFoundError:
        print(
            "Error: Could not find 'input.txt'. Please ensure it's in the same directory.")


if __name__ == "__main__":
    main()
