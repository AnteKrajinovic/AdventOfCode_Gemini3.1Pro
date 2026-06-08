def solve():
    with open("input.txt", "r") as f:
        lines = f.read().strip().split('\n')

    total_calibration_result = 0

    for line in lines:
        if not line.strip():
            continue

        # Parse the target value and the numbers
        test_val_str, nums_str = line.split(':')
        test_val = int(test_val_str)
        nums = list(map(int, nums_str.strip().split()))

        # Keep track of all possible results evaluating strictly left-to-right
        possible_values = [nums[0]]

        for num in nums[1:]:
            next_values = []
            for val in possible_values:
                # 1. Addition
                if val + num <= test_val:
                    next_values.append(val + num)

                # 2. Multiplication
                if val * num <= test_val:
                    next_values.append(val * num)

                # 3. Concatenation (||)
                concat_val = int(str(val) + str(num))
                if concat_val <= test_val:
                    next_values.append(concat_val)

            possible_values = next_values

        # If the target value is reachable, add it to our total
        if test_val in possible_values:
            total_calibration_result += test_val

    print(f"Total calibration result: {total_calibration_result}")


if __name__ == "__main__":
    solve()
