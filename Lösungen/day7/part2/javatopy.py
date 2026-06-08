import os


def concatenate(left: int, right: int) -> int:
    """
    Mathematically concatenates two integers (e.g., 12 and 345 becomes 12345).
    This avoids string conversion overhead which speeds up the recursive search.
    """
    if right == 0:
        return left * 10

    multiplier = 1
    temp = right

    while temp > 0:
        multiplier *= 10
        temp //= 10  # Integer division in Python

    return left * multiplier + right


def can_produce_target(target: int, numbers: list[int], current_index: int, current_value: int) -> bool:
    # Optimization: all operators (+, *, ||) strictly increase the value
    # If we exceed the target early, prune this branch to reduce runtime significantly.
    if current_value > target:
        return False

    # Base case: we've used all numbers, check if the calculated value matches the target
    if current_index == len(numbers):
        return current_value == target

    next_num = numbers[current_index]

    # 1. Try addition
    if can_produce_target(target, numbers, current_index + 1, current_value + next_num):
        return True

    # 2. Try multiplication
    if can_produce_target(target, numbers, current_index + 1, current_value * next_num):
        return True

    # 3. Try concatenation (||)
    concatenated_value = concatenate(current_value, next_num)
    if can_produce_target(target, numbers, current_index + 1, concatenated_value):
        return True

    # No valid configurations found
    return False


def main():
    # Use the current directory to reliably find the input file
    current_dir = os.path.dirname(os.path.abspath(__file__))
    input_file_path = os.path.join(current_dir, "input.txt")

    total_calibration_result = 0

    try:
        with open(input_file_path, 'r') as file:
            for line in file:
                line = line.strip()
                if not line:
                    continue

                # Split by colon to get the target value and the rest of the numbers
                parts = line.split(":")
                target_value = int(parts[0].strip())

                # Split the remaining part by whitespace and convert to integers
                numbers = [int(num) for num in parts[1].split()]

                # Start the check with the first element acting as the initial current value
                if can_produce_target(target_value, numbers, 1, numbers[0]):
                    total_calibration_result += target_value

        print(f"Total Calibration Result: {total_calibration_result}")

    except FileNotFoundError:
        print(f"Input file not found at: {input_file_path}")


if __name__ == "__main__":
    main()
