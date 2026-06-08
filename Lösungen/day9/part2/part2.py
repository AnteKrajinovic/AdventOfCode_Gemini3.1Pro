def solve():
    with open("input.txt", "r") as f:
        input_string = f.read().strip()

    files = {}
    free_spaces = []

    pos = 0
    file_id = 0
    # Parse the input to get file locations and free space locations
    for i, char in enumerate(input_string):
        length = int(char)
        if i % 2 == 0:  # File
            if length > 0:
                files[file_id] = (pos, length)
            file_id += 1
            pos += length
        else:           # Free space
            if length > 0:
                free_spaces.append([pos, length])
            pos += length

    max_file_id = file_id - 1

    # Process files in decreasing order of file ID
    for fid in range(max_file_id, -1, -1):
        if fid not in files:
            continue

        file_pos, file_length = files[fid]

        # Find the first suitable free space to the left of the file
        best_space_idx = -1
        for idx, space in enumerate(free_spaces):
            if space[0] >= file_pos:
                break  # We can only move files to the left
            if space[1] >= file_length:
                best_space_idx = idx
                break

        # If a suitable space is found, move the file
        if best_space_idx != -1:
            space = free_spaces[best_space_idx]

            # Update the file's position
            files[fid] = (space[0], file_length)

            # Update the free space's position and remaining length
            space[0] += file_length
            space[1] -= file_length

    # Calculate the checksum
    checksum = 0
    for fid, (start_pos, length) in files.items():
        for i in range(length):
            checksum += fid * (start_pos + i)

    print(f"Filesystem checksum: {checksum}")


if __name__ == "__main__":
    solve()
