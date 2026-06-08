import os


def main():
    input_file = "input.txt"

    if not os.path.exists(input_file):
        print(f"Error: {input_file} not found.")
        return

    with open(input_file, "r") as f:
        line = f.read().strip()

    if not line:
        return

    # Step 1: Parse the disk map
    disk = []
    file_id = 0
    is_file = True

    for char in line:
        length = int(char)
        if is_file:
            disk.extend([file_id] * length)
            file_id += 1
        else:
            disk.extend([-1] * length)
        is_file = not is_file

    # Step 2: Compact the disk
    # moving file blocks one at a time from the end of the disk to the leftmost free space block
    left = 0
    right = len(disk) - 1

    while left < right:
        # Find the leftmost free space
        if disk[left] != -1:
            left += 1
            continue

        # Find the rightmost file block
        if disk[right] == -1:
            right -= 1
            continue

        # Move the file block to the free space
        disk[left] = disk[right]
        disk[right] = -1

        left += 1
        right -= 1

    # Step 3: Calculate the resulting checksum
    checksum = 0
    for i, id_val in enumerate(disk):
        if id_val != -1:
            checksum += i * id_val
        else:
            # After compacting, all the remaining file blocks are contiguous,
            # so we stop once we hit the first free space (-1).
            break

    print(f"Resulting checksum: {checksum}")


if __name__ == "__main__":
    main()
