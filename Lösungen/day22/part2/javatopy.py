def next_secret(secret: int) -> int:
    # Step 1: Multiply by 64, mix, prune
    secret = (secret ^ (secret * 64)) % 16777216
    # Step 2: Divide by 32 (round down), mix, prune
    secret = (secret ^ (secret // 32)) % 16777216
    # Step 3: Multiply by 2048, mix, prune
    secret = (secret ^ (secret * 2048)) % 16777216

    return secret


def main():
    # Because the price change between consecutive prices is always between -9 and 9,
    # there are 19 possible values for each change (+9 translates range to 0-18).
    # For a sequence of 4 changes, there are at most 19^4 = 130,321 possible sequences.
    global_totals = [0] * 130321

    # We use an array to track if a specific buyer has already seen a sequence of changes
    # so that we only count the *first* occurrence of any sequence for each buyer.
    seen_by_buyer = [-1] * 130321

    try:
        # Assuming input.txt is in the same directory
        with open("input.txt", "r") as file:
            lines = file.readlines()

            buyer_id = 0
            for line in lines:
                line = line.strip()
                if not line:
                    continue

                secret = int(line)

                # Track 2001 prices for this buyer (initial price + 2000 new prices)
                prices = [0] * 2001
                prices[0] = secret % 10

                for i in range(1, 2001):
                    secret = next_secret(secret)
                    prices[i] = secret % 10

                # Loop through the sequence of price changes 4 at a time
                for i in range(4, 2001):
                    c1 = prices[i - 3] - prices[i - 4] + 9
                    c2 = prices[i - 2] - prices[i - 3] + 9
                    c3 = prices[i - 1] - prices[i - 2] + 9
                    c4 = prices[i] - prices[i - 1] + 9

                    # Base-19 encode the 4 changes into a single unique index
                    seq_index = (c1 * 6859) + (c2 * 361) + (c3 * 19) + c4

                    # If we haven't processed this sequence for the current buyer yet
                    if seen_by_buyer[seq_index] != buyer_id:
                        # Mark as seen for this buyer
                        seen_by_buyer[seq_index] = buyer_id
                        # Add bananas to global totals
                        global_totals[seq_index] += prices[i]

                buyer_id += 1

    except FileNotFoundError:
        print("Error: input.txt not found.")
        return

    # Find the maximum bananas across all possible sequences
    max_bananas = max(global_totals)
    print(f"Most bananas you can get: {max_bananas}")


if __name__ == "__main__":
    main()
