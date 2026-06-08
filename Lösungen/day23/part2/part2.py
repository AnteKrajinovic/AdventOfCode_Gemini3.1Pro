from collections import defaultdict


def bron_kerbosch(R, P, X, adj, max_clique):
    """
    R: The current clique being grown
    P: The prospective nodes that can be added to the clique
    X: The excluded nodes that cannot be added 
    """
    if not P and not X:
        if len(R) > len(max_clique[0]):
            max_clique[0] = R.copy()
        return

    # Choose a pivot vertex to minimize recursive branching
    pivot = next(iter(P.union(X)))

    for v in list(P.difference(adj[pivot])):
        bron_kerbosch(
            R.union({v}),
            P.intersection(adj[v]),
            X.intersection(adj[v]),
            adj,
            max_clique
        )
        P.remove(v)
        X.add(v)


def main():
    adj = defaultdict(set)
    vertices = set()

    # Read the input from a file named input.txt
    with open("input.txt", "r") as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            u, v = line.split('-')
            adj[u].add(v)
            adj[v].add(u)
            vertices.add(u)
            vertices.add(v)

    # We use a list to pass it by reference and keep track of the largest found clique
    max_clique = [set()]

    # Run the Bron-Kerbosch algorithm
    bron_kerbosch(set(), vertices, set(), adj, max_clique)

    # Sort the largest string clique alphabetically and join by commas
    password = ",".join(sorted(max_clique[0]))
    print(f"The password to get into the LAN party is: {password}")


if __name__ == "__main__":
    main()
