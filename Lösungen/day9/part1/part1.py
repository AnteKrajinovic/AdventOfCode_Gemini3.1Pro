def solve():
    with open("input.txt", "r") as f:
        input_string = f.read().strip()

    # Parse the disk map
    disk = []
    file_id = 0
    is_file = True

    for char in input_string:
        length = int(char)
        if is_file:
            disk.extend([file_id] * length)
            file_id += 1
        else:
            disk.extend(['.'] * length)
        is_file = not is_file

    # Compact the disk
    left = 0
    right = len(disk) - 1

    while True:
        # Find the next free space block from the left
        while left < len(disk) and disk[left] != '.':
            left += 1

        # Find the next file block from the right
        while right >= 0 and disk[right] == '.':
            right -= 1

        # Stop if there are no more gaps remaining between file blocks
        if left >= right:
            break

        # Move the file block to the free space
        disk[left], disk[right] = disk[right], '.'
        left += 1
        right -= 1

    # Calculate the checksum
    checksum = 0
    for pos, val in enumerate(disk):
        if val != '.':
            checksum += pos * val

    print(f"Filesystem checksum: {checksum}")


if __name__ == "__main__":
    solve()
