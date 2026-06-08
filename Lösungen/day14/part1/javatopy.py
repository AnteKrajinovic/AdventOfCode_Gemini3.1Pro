import re


def main():
    input_file = "input.txt"  # Ensure the input is saved in this file
    width = 101
    height = 103
    time = 100

    q1 = q2 = q3 = q4 = 0

    # Regular expression to extract positions and velocities
    pattern = re.compile(r"p=(-?\d+),(-?\d+) v=(-?\d+),(-?\d+)")

    try:
        with open(input_file, 'r') as f:
            for line in f:
                match = pattern.search(line)
                if match:
                    p_x = int(match.group(1))
                    p_y = int(match.group(2))
                    v_x = int(match.group(3))
                    v_y = int(match.group(4))

                    # Calculate position after `time` seconds
                    # Python's modulo operator wraps negative numbers properly
                    final_x = (p_x + v_x * time) % width
                    final_y = (p_y + v_y * time) % height

                    # Check quadrants
                    if final_x < width // 2 and final_y < height // 2:
                        q1 += 1
                    elif final_x > width // 2 and final_y < height // 2:
                        q2 += 1
                    elif final_x < width // 2 and final_y > height // 2:
                        q3 += 1
                    elif final_x > width // 2 and final_y > height // 2:
                        q4 += 1

        safety_factor = q1 * q2 * q3 * q4
        print(f"Safety Factor: {safety_factor}")

    except FileNotFoundError:
        print(f"Error: The file '{input_file}' was not found.")
    except Exception as e:
        print(f"An error occurred: {e}")


if __name__ == "__main__":
    main()
