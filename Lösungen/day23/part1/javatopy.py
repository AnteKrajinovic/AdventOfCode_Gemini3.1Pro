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

    triangles = set()
    nodes = list(graph.keys())
    n = len(nodes)

    # Find all sets of three interconnected computers
    for i in range(n):
        u = nodes[i]
        for j in range(i + 1, n):
            v = nodes[j]
            if v in graph[u]:
                for k in range(j + 1, n):
                    w = nodes[k]
                    if w in graph[u] and w in graph[v]:
                        # frozenset is used here because standard sets are not hashable
                        # and cannot be added to another set in Python
                        triangle = frozenset([u, v, w])
                        triangles.add(triangle)

    # Count how many sets contain at least one computer starting with 't'
    count = 0
    for triangle in triangles:
        if any(node.startswith("t") for node in triangle):
            count += 1

    print(
        f"Sets of three inter-connected computers containing at least one computer with a name that starts with t: {count}")


if __name__ == "__main__":
    main()
