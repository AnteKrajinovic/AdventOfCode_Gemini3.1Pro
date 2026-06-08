import os


def can_produce_target(target: int, numbers: list[int], current_index: int, current_value: int) -> bool:
    # Base case: we've used all numbers, check if the calculated value matches the target
    if current_index == len(numbers):
        return current_value == target

    # Optional optimization: since all operators strictly increase the value (given positive numbers),
    # we can prune the search tree early if we've already exceeded the target.
    # if current_value > target:
    #     return False

    # 1. Try addition
    if can_produce_target(target, numbers, current_index + 1, current_value + numbers[current_index]):
        return True

    # 2. Try multiplication
    if can_produce_target(target, numbers, current_index + 1, current_value * numbers[current_index]):
        return True

    # Neither configuration resulted in the target value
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

                # Check if any combination of operators can evaluate to the target value
                # We start at index 1, using the first number as the initial accumulator value
                if can_produce_target(target_value, numbers, 1, numbers[0]):
                    total_calibration_result += target_value

        print(f"Total Calibration Result: {total_calibration_result}")

    except FileNotFoundError:
        print(f"Input file not found at: {input_file_path}")


if __name__ == "__main__":
    main()
