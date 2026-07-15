import os
import re
import hashlib
from collections import defaultdict
from dataclasses import dataclass


SUPPORTED_EXTENSIONS = (".py", ".java")
MIN_DUPLICATE_LINES = 8


@dataclass
class DuplicateBlock:
    start_line: int
    end_line: int


def get_source_files(directory, extensions=SUPPORTED_EXTENSIONS):
    """Recursively collect source files."""
    source_files = []

    for root, _, files in os.walk(directory):
        for file in files:
            if file.endswith(extensions):
                source_files.append(os.path.join(root, file))

    return source_files


def normalize_line(line):
    """
    Normalize code lines to detect logical duplication
    instead of exact text duplication.

    Examples:
        total = 5     -> VAR = NUM
        name = "Max"  -> VAR = STR
    """

    line = line.strip()

    if not line:
        return None

    # Ignore comments
    if (
        line.startswith("#")
        or line.startswith("//")
        or line.startswith("*")
        or line in {"{", "}", "(", ")", "pass"}
    ):
        return None

    # Remove inline comments
    line = re.sub(r"#.*", "", line)
    line = re.sub(r"//.*", "", line)

    # Replace strings
    line = re.sub(r'".*?"', "STR", line)
    line = re.sub(r"'.*?'", "STR", line)

    # Replace numbers
    line = re.sub(r"\b\d+\b", "NUM", line)

    # Replace variable names
    # Keep keywords intact
    keywords = {
        "if", "for", "while", "return", "class",
        "def", "import", "from", "try", "except",
        "else", "elif", "with", "as", "True",
        "False", "None"
    }

    tokens = re.findall(r"[A-Za-z_][A-Za-z0-9_]*|\S", line)

    normalized_tokens = []

    for token in tokens:
        if re.match(r"[A-Za-z_][A-Za-z0-9_]*", token):
            if token not in keywords:
                normalized_tokens.append("VAR")
            else:
                normalized_tokens.append(token)
        else:
            normalized_tokens.append(token)

    normalized = " ".join(normalized_tokens)

    return normalized.strip()


def build_windows(lines, window_size):
    """
    Create sliding windows and hash them.
    """

    windows = defaultdict(list)

    for i in range(len(lines) - window_size + 1):

        window = lines[i:i + window_size]

        normalized_chunk = "\n".join(code for _, code in window)

        chunk_hash = hashlib.md5(
            normalized_chunk.encode("utf-8")
        ).hexdigest()

        start_line = window[0][0]
        end_line = window[-1][0]

        windows[chunk_hash].append(
            {
                "start": start_line,
                "end": end_line,
                "content": normalized_chunk
            }
        )

    return windows


def merge_overlapping_blocks(blocks):
    """
    Merge overlapping duplicate regions.
    """

    if not blocks:
        return []

    sorted_blocks = sorted(blocks, key=lambda b: b.start_line)

    merged = [sorted_blocks[0]]

    for current in sorted_blocks[1:]:

        previous = merged[-1]

        if current.start_line <= previous.end_line:
            previous.end_line = max(
                previous.end_line,
                current.end_line
            )
        else:
            merged.append(current)

    return merged


def analyze_file(filepath, min_duplicate_lines):
    """
    Analyze a single file for duplicate blocks.
    """

    try:
        with open(
            filepath,
            "r",
            encoding="utf-8",
            errors="ignore"
        ) as f:
            raw_lines = f.readlines()

    except Exception:
        return []

    normalized_lines = []

    for line_number, line in enumerate(raw_lines, start=1):

        normalized = normalize_line(line)

        if normalized:
            normalized_lines.append(
                (line_number, normalized)
            )

    if len(normalized_lines) < min_duplicate_lines:
        return []

    windows = build_windows(
        normalized_lines,
        min_duplicate_lines
    )

    duplicates = []

    for _, occurrences in windows.items():

        if len(occurrences) < 2:
            continue

        blocks = [
            DuplicateBlock(o["start"], o["end"])
            for o in occurrences
        ]

        merged = merge_overlapping_blocks(blocks)

        if len(merged) > 1:
            duplicates.append(
                {
                    "locations": merged,
                    "preview": occurrences[0]["content"]
                }
            )

    return duplicates


def scan_project(directory, min_duplicate_lines=MIN_DUPLICATE_LINES):
    """
    Scan an entire project.
    """

    results = {}

    files = get_source_files(directory)

    for filepath in files:

        duplicates = analyze_file(
            filepath,
            min_duplicate_lines
        )

        if duplicates:
            results[filepath] = duplicates

    return results


def print_results(results):
    """
    Pretty-print duplicate report.
    """

    if not results:
        print("\n No major duplication found.")
        return

    total_blocks = 0

    print("\n" + "=" * 80)
    print(" DUPLICATE CODE REPORT ")
    print("=" * 80)

    for filepath, duplicates in results.items():

        print(f"\n FILE: {filepath}")
        print("-" * 80)

        for index, duplicate in enumerate(duplicates, start=1):

            total_blocks += 1

            print(f"\nDuplicate Block #{index}")

            for location in duplicate["locations"]:
                print(
                    f"  ► Lines "
                    f"{location.start_line}"
                    f"-{location.end_line}"
                )

            print("\n  Preview:")

            preview_lines = duplicate["preview"].split("\n")[:5]

            for line in preview_lines:
                print(f"    {line}")

            print("    ...")

    print("\n" + "=" * 80)
    print(f"Total duplicate blocks found: {total_blocks}")
    print("=" * 80)


def main():

    target_directory = "."

    print(
        f"Scanning '{target_directory}' "
        f"for duplicate code..."
    )

    results = scan_project(
        target_directory,
        MIN_DUPLICATE_LINES
    )

    print_results(results)


if __name__ == "__main__":
    main()
