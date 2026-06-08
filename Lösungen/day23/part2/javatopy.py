import sys
from collections import defaultdict


def main():
    file_path = "input.txt"
    graph = defaultdict(set)

    # Read the file and build the graph
    try:
        with open(file_path, "r", encoding="utf-8") as f:
            for line in f:
                line = line.strip()
                if not line:
                    continue
                parts = line.split("-")
                u, v = parts[0], parts[1]

                graph[u].add(v)
                graph[v].add(u)
    except FileNotFoundError:
        print(f"Error reading file: {file_path} not found.")
        return
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    max_clique = set()

    # Helper function to find a pivot to optimize the recursive search
    def get_pivot(P, X):
        best_pivot = None
        max_degree = -1
        candidates = P.union(X)

        for v in candidates:
            # size of intersection between P and neighbors of v
            intersection = P.intersection(graph[v])
            if len(intersection) > max_degree:
                max_degree = len(intersection)
                best_pivot = v
        return best_pivot

    # Bron-Kerbosch algorithm to find all maximal cliques
    def bron_kerbosch(R, P, X):
        nonlocal max_clique
        if not P and not X:
            if len(R) > len(max_clique):
                max_clique = set(R)
            return

        pivot = get_pivot(P, X)
        P_without_N_pivot = set(P)
        if pivot is not None:
            P_without_N_pivot.difference_update(graph[pivot])

        # Iterate over a copy/list of P_without_N_pivot so we can safely modify P and X
        for v in list(P_without_N_pivot):
            bron_kerbosch(
                R.union({v}),
                P.intersection(graph[v]),
                X.intersection(graph[v])
            )
            P.remove(v)
            X.add(v)

    R = set()
    P = set(graph.keys())
    X = set()

    # Execute the algorithm
    bron_kerbosch(R, P, X)

    # Sort alphabetically and join with commas
    sorted_clique = sorted(list(max_clique))
    password = ",".join(sorted_clique)

    print(f"Password to get into the LAN party: {password}")


if __name__ == "__main__":
    main()
