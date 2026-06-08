def next_secret(secret: int) -> int:
    # Step 1: Multiply by 64, mix, prune
    secret = (secret ^ (secret * 64)) % 16777216
    # Step 2: Divide by 32 (round down), mix, prune
    secret = (secret ^ (secret // 32)) % 16777216
    # Step 3: Multiply by 2048, mix, prune
    secret = (secret ^ (secret * 2048)) % 16777216

    return secret


def main():
    total_sum = 0

    try:
        # Assuming input.txt is in the same directory
        with open("input.txt", "r") as file:
            for line in file:
                line = line.strip()
                if not line:
                    continue

                secret = int(line)

                # Simulate 2000 iterations for each buyer
                for _ in range(2000):
                    secret = next_secret(secret)

                total_sum += secret

    except FileNotFoundError:
        print("Error: input.txt not found.")
        return

    print(f"Sum of the 2000th secret numbers: {total_sum}")


if __name__ == "__main__":
    main()
