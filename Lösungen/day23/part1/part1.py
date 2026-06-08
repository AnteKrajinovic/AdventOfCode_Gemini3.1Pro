from collections import defaultdict


def main():
    adj = defaultdict(set)

    # Read the input from a file named input.txt
    with open("input.txt", "r") as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            u, v = line.split('-')
            adj[u].add(v)
            adj[v].add(u)

    triangles = set()

    # Find all sets of 3 inter-connected computers
    for u in adj:
        for v in adj[u]:
            for w in adj[v]:
                # Check if it forms a triangle/3-clique
                if u in adj[w]:
                    # Sort to prevent duplicates in our set
                    triangle = tuple(sorted([u, v, w]))
                    triangles.add(triangle)

    # Count how many contain at least one computer starting with 't'
    count = 0
    for triangle in triangles:
        if any(computer.startswith('t') for computer in triangle):
            count += 1

    print(f"Number of sets with at least one 't' computer: {count}")


if __name__ == "__main__":
    main()
