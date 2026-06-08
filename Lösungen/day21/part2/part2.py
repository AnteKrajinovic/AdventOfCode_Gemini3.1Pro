from itertools import permutations


def solve():
    with open('input.txt', 'r') as f:
        codes = [line.strip() for line in f if line.strip()]

    num_keypad = {
        '7': (0, 0), '8': (0, 1), '9': (0, 2),
        '4': (1, 0), '5': (1, 1), '6': (1, 2),
        '1': (2, 0), '2': (2, 1), '3': (2, 2),
        '0': (3, 1), 'A': (3, 2)
    }
    num_gap = (3, 0)

    dir_keypad = {
        '^': (0, 1), 'A': (0, 2),
        '<': (1, 0), 'v': (1, 1), '>': (1, 2)
    }
    dir_gap = (0, 0)

    def get_paths(start, end, keypad, gap):
        if start == end:
            return [""]
        r1, c1 = keypad[start]
        r2, c2 = keypad[end]
        dr = r2 - r1
        dc = c2 - c1
        moves = []
        if dr > 0:
            moves.extend(['v'] * dr)
        if dr < 0:
            moves.extend(['^'] * -dr)
        if dc > 0:
            moves.extend(['>'] * dc)
        if dc < 0:
            moves.extend(['<'] * -dc)

        valid_paths = []
        for p in set(permutations(moves)):
            r, c = r1, c1
            ok = True
            for m in p:
                if m == '^':
                    r -= 1
                elif m == 'v':
                    r += 1
                elif m == '<':
                    c -= 1
                elif m == '>':
                    c += 1
                if (r, c) == gap:
                    ok = False
                    break
            if ok:
                valid_paths.append("".join(p))
        return valid_paths

    memo_dir = {}

    def cost_dir(start, end, depth):
        if (start, end, depth) in memo_dir:
            return memo_dir[(start, end, depth)]

        paths = get_paths(start, end, dir_keypad, dir_gap)
        if depth == 1:
            ans = min(len(p) + 1 for p in paths)
        else:
            ans = float('inf')
            for p in paths:
                seq = p + 'A'
                cur_len = 0
                prev = 'A'
                for move in seq:
                    cur_len += cost_dir(prev, move, depth - 1)
                    prev = move
                ans = min(ans, cur_len)
        memo_dir[(start, end, depth)] = ans
        return ans

    def get_num_cost(code, depth):
        total_cost = 0
        prev = 'A'
        for char in code:
            paths = get_paths(prev, char, num_keypad, num_gap)
            min_cost = float('inf')
            for p in paths:
                seq = p + 'A'
                cur_cost = 0
                prev_dir = 'A'
                for move in seq:
                    cur_cost += cost_dir(prev_dir, move, depth)
                    prev_dir = move
                min_cost = min(min_cost, cur_cost)
            total_cost += min_cost
            prev = char
        return total_cost

    ans = 0
    for code in codes:
        # For part 2, there are 25 directional keypads robots are using
        cost = get_num_cost(code, 25)
        numeric_part = int(code[:-1])
        ans += cost * numeric_part
        print(f"{code}: {cost} * {numeric_part}")
    print(ans)


if __name__ == "__main__":
    solve()
