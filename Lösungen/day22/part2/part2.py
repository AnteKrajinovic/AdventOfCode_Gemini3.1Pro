from collections import defaultdict


def next_secret(secret):
    # Step 1: Multiply by 64, mix, and prune
    secret = (secret ^ (secret * 64)) % 16777216

    # Step 2: Divide by 32, round down, mix, and prune
    secret = (secret ^ (secret // 32)) % 16777216

    # Step 3: Multiply by 2048, mix, and prune
    secret = (secret ^ (secret * 2048)) % 16777216

    return secret


def solve():
    global_scores = defaultdict(int)

    # Assuming input.txt is in the same directory
    with open("input.txt", "r") as file:
        lines = [line.strip() for line in file if line.strip()]

    for line in lines:
        secret = int(line)
        prices = [secret % 10]

        # Generate the next 2000 prices
        for _ in range(2000):
            secret = next_secret(secret)
            prices.append(secret % 10)

        # Calculate the changes between consecutive prices
        changes = [prices[i] - prices[i-1] for i in range(1, len(prices))]

        # Keep track of which 4-change sequences we've already seen for THIS buyer
        seen = set()

        # Check every 4-consecutive-change window
        for i in range(len(changes) - 3):
            seq = (changes[i], changes[i+1], changes[i+2], changes[i+3])

            # The monkey only sells the FIRST time it sees a sequence
            if seq not in seen:
                seen.add(seq)
                # The price the monkey sells at is the one immediately following the 4 changes
                price = prices[i+4]
                global_scores[seq] += price

    # Find the maximum bananas we can get from the best sequence
    max_bananas = max(global_scores.values())

    print(f"The most bananas you can get is: {max_bananas}")


if __name__ == "__main__":
    solve()
