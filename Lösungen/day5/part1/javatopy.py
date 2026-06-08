def solve():
    rules = []
    middle_page_sum = 0

    with open("input.txt", "r") as f:
        lines = f.read().splitlines()

    parsing_rules = True
    for line in lines:
        line = line.strip()  # Entfernt alle versteckten Leerzeichen

        # Wenn die Zeile leer ist (oder nur aus Leerzeichen bestand)
        if not line:
            parsing_rules = False
            continue

        if parsing_rules:
            # Parse rule: X|Y
            parts = line.split("|")
            rules.append((int(parts[0].strip()), int(parts[1].strip())))
        else:
            # Parse update
            update = [int(p.strip()) for p in line.split(",")]

            positions = {page: i for i, page in enumerate(update)}

            is_correctly_ordered = True

            for x, y in rules:
                if x in positions and y in positions:
                    if positions[x] > positions[y]:
                        is_correctly_ordered = False
                        break

            if is_correctly_ordered:
                middle_page_sum += update[len(update) // 2]

    print(f"Sum of middle page numbers: {middle_page_sum}")


if __name__ == "__main__":
    solve()
