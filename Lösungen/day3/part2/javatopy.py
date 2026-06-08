import re


def main():
    try:
        # Read the corrupted memory from your input file
        # Make sure "input.txt" is in the same directory as this script
        with open("input.txt", "r", encoding="utf-8") as file:
            memory_data = file.read()

        # Define the regex pattern to match ANY of the three valid instructions:
        # 1. mul(X,Y) -> captures X in group 1, Y in group 2
        # 2. do()
        # 3. don't()
        pattern = re.compile(r"mul\((\d{1,3}),(\d{1,3})\)|do\(\)|don't\(\)")

        total_sum = 0
        is_enabled = True  # Instructions are enabled at the beginning

        # finditer iterates through all matches in the exact order they appear
        for match in pattern.finditer(memory_data):
            full_match = match.group(0)  # The entire matched string

            if full_match == "do()":
                is_enabled = True
            elif full_match == "don't()":
                is_enabled = False
            elif full_match.startswith("mul") and is_enabled:
                # Group 1 is the first number, Group 2 is the second number
                x = int(match.group(1))
                y = int(match.group(2))

                total_sum += (x * y)

        # Print the final result
        print(f"Total sum of enabled multiplications: {total_sum}")

    except FileNotFoundError:
        print("Error: The file 'input.txt' was not found.")


if __name__ == "__main__":
    main()
