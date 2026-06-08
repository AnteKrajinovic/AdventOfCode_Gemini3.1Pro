import os


class FileBlock:
    def __init__(self, file_id, pos, length):
        self.id = file_id
        self.pos = pos
        self.len = length


class SpaceBlock:
    def __init__(self, pos, length):
        self.pos = pos
        self.len = length


def main():
    input_file = "input.txt"

    if not os.path.exists(input_file):
        print(f"Error: {input_file} not found.")
        return

    with open(input_file, "r") as f:
        line = f.read().strip()

    if not line:
        return

    files = []
    spaces = []

    # Step 1: Parse the disk map into explicit files and spaces
    pos = 0
    file_id = 0

    for i, char in enumerate(line):
        length = int(char)
        if i % 2 == 0:
            files.append(FileBlock(file_id, pos, length))
            file_id += 1
        else:
            if length > 0:
                spaces.append(SpaceBlock(pos, length))
        pos += length

    # Step 2: Compact the disk by moving whole files
    # Process files in decreasing order of ID
    for f in reversed(files):
        # Find leftmost space that is to the left of the file and large enough
        for j, s in enumerate(spaces):
            if s.pos >= f.pos:
                # Space is to the right of the file, no need to keep searching
                break

            if s.len >= f.len:
                # Move the file
                f.pos = s.pos

                # Update the available space
                s.pos += f.len
                s.len -= f.len

                # Remove fully consumed spaces
                if s.len == 0:
                    spaces.pop(j)

                break  # Stop looking for a space for this file

    # Step 3: Calculate the resulting checksum
    checksum = 0
    for f in files:
        # Sum positions to calculate checksum for this file
        for k in range(f.len):
            checksum += (f.pos + k) * f.id

    print(f"Resulting checksum: {checksum}")


if __name__ == "__main__":
    main()
