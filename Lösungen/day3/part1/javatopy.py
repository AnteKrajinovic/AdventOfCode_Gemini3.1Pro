import re


def main():
    try:
        # 1. Read the corrupted memory from your input file
        # Make sure your input text is saved in a file named "input.txt" in the same folder
        with open("input.txt", "r", encoding="utf-8") as file:
            memory_data = file.read()

        # 2. Define the regex pattern
        # r"..." denotes a raw string, which makes typing backslashes easier in Python
        # mul\( matches the literal "mul("
        # (\d{1,3}) captures a 1 to 3 digit number
        # , matches the literal comma
        # \) matches the literal closing parenthesis
        pattern = r"mul\((\d{1,3}),(\d{1,3})\)"

        # 3. Find all matches in the input string
        # re.findall returns a list of tuples containing the matched groups, e.g., [('2', '4'), ('5', '5')]
        matches = re.findall(pattern, memory_data)

        # 4. Multiply each pair and sum them up
        # We convert the string tuples to integers, multiply them, and sum the results
        total_sum = sum(int(x) * int(y) for x, y in matches)

        # 5. Print the final result
        print(f"Total sum of valid multiplications: {total_sum}")

    except FileNotFoundError:
        print("Error: The file 'input.txt' was not found.")


if __name__ == "__main__":
    main()
