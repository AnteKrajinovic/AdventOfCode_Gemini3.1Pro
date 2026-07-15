"""
code_quality_check.py

Static code-quality scanner for .py and .java source trees.

Rates every source file on four axes, matching the thesis rubric:
    - Wartbarkeit  (Maintainability) -> cyclomatic complexity (McCabe)
    - Lesbarkeit   (Readability)     -> naming, formatting, control flow
    - Modularitaet (Modularity)      -> functions/classes, responsibility split
    - Robustheit   (Robustness)      -> error handling around risky operations

Note on Robustheit: this is a static heuristic, not real data-flow analysis.
It only checks whether risky calls sit inside a try/except (or try/catch)
block -- an empty except still counts as "covered". Treat ratings as a
starting point for manual review, not a final verdict.

Usage:
    python code_quality_check.py [root_folder] [-o output.csv]

Requires:
    pip install lizard pandas --break-system-packages
"""

from __future__ import annotations

import argparse
import ast
import io
import re
import sys
import tokenize
from dataclasses import dataclass, field
from pathlib import Path

import lizard
import pandas as pd

####################################################################################
# Configuration
####################################################################################

EXCLUDED_DIRS = {
    ".git", ".hg", ".svn", "__pycache__", ".venv", "venv", "env",
    "node_modules", "build", "dist", "target", ".idea", ".vscode",
    ".pytest_cache", ".mypy_cache", "site-packages",
}

SOURCE_EXTENSIONS = {".py", ".java"}

# Thresholds straight from the thesis table (2.3.1)
CC_HIGH_MAX = 10
CC_MEDIUM_MAX = 20

# Keywords excluded from identifier statistics so control-flow words never
# get mistaken for "cryptic short names" or dilute the average length.
PYTHON_KEYWORDS = {
    "False", "None", "True", "and", "as", "assert", "async", "await",
    "break", "class", "continue", "def", "del", "elif", "else", "except",
    "finally", "for", "from", "global", "if", "import", "in", "is",
    "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try",
    "while", "with", "yield", "self", "cls",
}

JAVA_KEYWORDS = {
    "abstract", "assert", "boolean", "break", "byte", "case", "catch",
    "char", "class", "const", "continue", "default", "do", "double",
    "else", "enum", "extends", "final", "finally", "float", "for", "goto",
    "if", "implements", "import", "instanceof", "int", "interface", "long",
    "native", "new", "null", "package", "private", "protected", "public",
    "return", "short", "static", "strictfp", "super", "switch",
    "synchronized", "this", "throw", "throws", "transient", "try", "void",
    "volatile", "while", "var", "record", "sealed", "permits", "yield",
    "true", "false",
}

IDENTIFIER_RE = re.compile(r"\b[a-zA-Z_][a-zA-Z0-9_]*\b")

# camelCase / snake_case detectors, used for the naming-consistency check
CAMEL_RE = re.compile(r"^[a-z][a-zA-Z0-9]*[A-Z][a-zA-Z0-9]*$")
SNAKE_RE = re.compile(r"^[a-z0-9]+(_[a-z0-9]+)+$")

# "Kritische Datei-, Eingabe- und Konvertierungsoperationen" (2.3.5): calls
# that can throw on bad input and therefore warrant validation/handling.
PYTHON_RISKY_CALLS = {
    "open", "int", "float", "eval", "exec", "compile", "input",
    "loads", "load", "urlopen", "system", "remove", "unlink", "connect",
    "execute", "fromstring", "run", "call", "check_output", "Popen",
    "read", "readline", "readlines", "write",
}

JAVA_RISKY_PATTERNS = [
    r"\bnew\s+File\w*\s*\(",
    r"\bnew\s+Scanner\s*\(",
    r"\bnew\s+FileReader\s*\(",
    r"\bnew\s+FileWriter\s*\(",
    r"\bnew\s+FileInputStream\s*\(",
    r"\bnew\s+FileOutputStream\s*\(",
    r"\bnew\s+BufferedReader\s*\(",
    r"\bnew\s+ObjectInputStream\s*\(",
    r"\bInteger\.parseInt\s*\(",
    r"\bDouble\.parseDouble\s*\(",
    r"\bFloat\.parseFloat\s*\(",
    r"\bLong\.parseLong\s*\(",
    r"\.readLine\s*\(",
    r"\.read\s*\(",
    r"\bClass\.forName\s*\(",
    r"\.executeQuery\s*\(",
    r"\.executeUpdate\s*\(",
    r"\bDriverManager\.getConnection\s*\(",
]

# >= this coverage ratio of risky calls sitting inside try/except -> Hoch
ROBUSTNESS_HIGH_MIN = 0.8
# >= this ratio -> Mittel; below it -> Gering
ROBUSTNESS_MEDIUM_MIN = 0.4


####################################################################################
# Data model
####################################################################################

@dataclass
class FileResult:
    path: str
    language: str
    avg_cc: float
    max_cc: float
    pct_functions_low_maintainability: float
    maintainability: str
    avg_identifier_length: float
    short_identifier_ratio: float
    blank_line_ratio: float
    naming_consistency_ratio: float
    readability: str
    function_count: int
    class_count: int
    avg_function_length: float
    modularity_dominant_function_ratio: float
    modularity: str
    risky_operation_count: int
    risky_operations_covered: int
    robustness_coverage_ratio: float
    robustness: str
    warnings: list[str] = field(default_factory=list)


####################################################################################
# File discovery
####################################################################################

def find_source_files(root: str) -> list[str]:
    files = []
    for path, dirnames, filenames in Path(root).walk():
        dirnames[:] = [d for d in dirnames if d not in EXCLUDED_DIRS and not d.startswith(".")]
        for f in filenames:
            if Path(f).suffix in SOURCE_EXTENSIONS:
                files.append(str(path / f))
    return sorted(files)


####################################################################################
# Maintainability (cyclomatic complexity)
####################################################################################

def rate_cc(cc: float) -> str:
    if cc <= CC_HIGH_MAX:
        return "High"
    if cc <= CC_MEDIUM_MAX:
        return "Medium"
    return "Low"


def maintainability_stats(analysis) -> tuple[float, float, float, str]:
    """Per-function CC, aggregated to the file level.

    Rated mainly on the average CC. But if one function is much worse
    than the average (2+ rating levels), the file rating drops by one
    level -- a single bad function shouldn't be fully hidden by the rest
    of the file looking fine.
    """
    functions = analysis.function_list

    if not functions:
        return 1.0, 1.0, 0.0, "High"

    ccs = [f.cyclomatic_complexity for f in functions]
    avg_cc = sum(ccs) / len(ccs)
    max_cc = max(ccs)
    pct_low = sum(1 for c in ccs if rate_cc(c) == "Low") / len(ccs) * 100

    levels = ["High", "Medium", "Low"]
    avg_rating = rate_cc(avg_cc)
    max_rating = rate_cc(max_cc)
    if levels.index(max_rating) - levels.index(avg_rating) >= 2:
        final_rating = levels[levels.index(avg_rating) + 1]
    else:
        final_rating = avg_rating

    return avg_cc, max_cc, pct_low, final_rating


####################################################################################
# Readability
####################################################################################

def extract_python_identifiers(source: str) -> tuple[list[str], list[str]]:
    """Tokenize-based extraction so comments/strings never pollute identifiers."""
    identifiers, warnings = [], []
    try:
        tokens = tokenize.generate_tokens(io.StringIO(source).readline)
        for tok in tokens:
            if tok.type == tokenize.NAME and tok.string not in PYTHON_KEYWORDS:
                identifiers.append(tok.string)
    except (tokenize.TokenizeError, IndentationError, SyntaxError) as e:
        warnings.append(f"tokenize failed ({e}); falling back to regex extraction")
        identifiers = [
            i for i in IDENTIFIER_RE.findall(strip_python_comments_strings(source))
            if i not in PYTHON_KEYWORDS
        ]
    return identifiers, warnings


def strip_python_comments_strings(source: str) -> str:
    # crude fallback only used if tokenize chokes on the file
    source = re.sub(r"#.*", "", source)
    source = re.sub(r'("""|\'\'\')(.*?)\1', "", source, flags=re.DOTALL)
    source = re.sub(r'"(?:\\.|[^"\\])*"', "", source)
    source = re.sub(r"'(?:\\.|[^'\\])*'", "", source)
    return source


def strip_java_comments_strings(source: str) -> str:
    source = re.sub(r"/\*.*?\*/", "", source, flags=re.DOTALL)
    source = re.sub(r"//.*", "", source)
    source = re.sub(r'"(?:\\.|[^"\\])*"', "", source)
    source = re.sub(r"'(?:\\.|[^'\\])*'", "", source)
    return source


def extract_java_identifiers(source: str) -> list[str]:
    cleaned = strip_java_comments_strings(source)
    return [i for i in IDENTIFIER_RE.findall(cleaned) if i not in JAVA_KEYWORDS]


def naming_consistency_ratio(identifiers: list[str]) -> float:
    """Fraction of multi-word identifiers that follow the file's dominant
    naming convention (camelCase vs snake_case)."""
    multi_word = [i for i in identifiers if CAMEL_RE.match(i) or SNAKE_RE.match(i)]
    if not multi_word:
        return 1.0  # nothing to be inconsistent about

    camel = sum(1 for i in multi_word if CAMEL_RE.match(i))
    snake = len(multi_word) - camel
    dominant = max(camel, snake)
    return dominant / len(multi_word)


def readability_stats(
    file_path: str, language: str, avg_cc: float
) -> tuple[float, float, float, float, str, list[str]]:
    """Naming, formatting AND control-flow clarity.

    Adds cyclomatic complexity as a 5th scoring factor, since hard-to-follow
    control flow is also a readability issue, not just naming/formatting.
    """
    warnings = []
    with open(file_path, encoding="utf8", errors="ignore") as f:
        source = f.read()
    lines = source.splitlines()

    if language == "py":
        identifiers, tok_warnings = extract_python_identifiers(source)
        warnings.extend(tok_warnings)
    else:
        identifiers = extract_java_identifiers(source)

    if identifiers:
        avg_len = sum(len(i) for i in identifiers) / len(identifiers)
        short_ratio = sum(len(i) <= 2 for i in identifiers) / len(identifiers)
    else:
        avg_len, short_ratio = 0.0, 0.0

    blank_lines = sum(1 for line in lines if line.strip() == "")
    blank_ratio = blank_lines / max(len(lines), 1)

    consistency = naming_consistency_ratio(identifiers)

    score = 0
    score += avg_len >= 6
    score += short_ratio < 0.15
    score += 0.04 <= blank_ratio <= 0.20  # too many blank lines is also a smell
    score += consistency >= 0.85
    score += avg_cc <= 15  # control-flow clarity, see docstring above

    if score >= 4:
        rating = "High"
    elif score >= 2:
        rating = "Medium"
    else:
        rating = "Low"

    return avg_len, short_ratio, blank_ratio, consistency, rating, warnings


####################################################################################
# Modularity
####################################################################################

CLASS_RE = re.compile(r"^\s*(?:public\s+|private\s+|protected\s+|abstract\s+|final\s+|static\s+)*class\s+\w+")


def count_classes(file_path: str, language: str) -> int:
    with open(file_path, encoding="utf8", errors="ignore") as f:
        source = f.read()
    cleaned = strip_java_comments_strings(source) if language == "java" else strip_python_comments_strings(source)
    return sum(1 for line in cleaned.splitlines() if CLASS_RE.match(line))


def modularity_stats(analysis, class_count: int) -> tuple[int, float, float, str]:
    """Function/class split, plus a check for a single dominant function.

    Counting units and averaging their length can miss the case where one
    huge function does most of the work and a few tiny helpers pad out the
    count. dominant_ratio (largest function's share of all function code)
    catches that and caps the rating at "Mittel" when one function dominates.
    """
    functions = analysis.function_list
    function_count = len(functions)

    if function_count == 0 and class_count == 0:
        return 0, 0.0, 0.0, "Low"

    avg_length = sum(f.length for f in functions) / function_count if function_count else 0.0

    total_func_length = sum(f.length for f in functions)
    max_func_length = max((f.length for f in functions), default=0)
    dominant_ratio = max_func_length / total_func_length if total_func_length else 0.0

    # A file can be modular through classes, functions, or both. Splitting
    # logic across several classes with reasonably short methods counts as
    # high modularity even if a single class has few standalone functions.
    has_multiple_units = (function_count + class_count) >= 5
    reasonable_length = avg_length <= 40 if function_count else True
    no_dominant_function = dominant_ratio <= 0.6

    if has_multiple_units and reasonable_length and no_dominant_function:
        rating = "High"
    elif (function_count + class_count) >= 2:
        rating = "Medium"
    else:
        rating = "Low"

    return function_count, avg_length, dominant_ratio, rating


####################################################################################
# Robustheit (exception handling / input validation)
####################################################################################

def _blank_out(match: re.Match) -> str:
    """Replace matched text with spaces but keep newlines, so line numbers
    computed later still line up with the original source."""
    return "".join(ch if ch == "\n" else " " for ch in match.group(0))


def _blank_comments_and_strings(source: str, language: str) -> str:
    if language == "java":
        source = re.sub(r"/\*.*?\*/", _blank_out, source, flags=re.DOTALL)
        source = re.sub(r"//[^\n]*", _blank_out, source)
    else:
        source = re.sub(r'("""|\'\'\')(.*?)\1', _blank_out, source, flags=re.DOTALL)
        source = re.sub(r"#[^\n]*", _blank_out, source)
    source = re.sub(r'"(?:\\.|[^"\\\n])*"', _blank_out, source)
    source = re.sub(r"'(?:\\.|[^'\\\n])*'", _blank_out, source)
    return source


def _line_of(source: str, index: int) -> int:
    return source.count("\n", 0, index) + 1


def _find_matching_brace(source: str, open_idx: int) -> int | None:
    depth = 0
    for i in range(open_idx, len(source)):
        if source[i] == "{":
            depth += 1
        elif source[i] == "}":
            depth -= 1
            if depth == 0:
                return i
    return None


def java_try_spans(source: str) -> list[tuple[int, int]]:
    blanked = _blank_comments_and_strings(source, "java")
    spans = []
    for m in re.finditer(r"\btry\b\s*\{", blanked):
        brace_idx = m.end() - 1
        end_idx = _find_matching_brace(blanked, brace_idx)
        if end_idx is not None:
            spans.append((_line_of(blanked, m.start()), _line_of(blanked, end_idx)))
    return spans


def java_risky_calls(source: str) -> list[tuple[str, int]]:
    blanked = _blank_comments_and_strings(source, "java")
    calls = []
    for pattern in JAVA_RISKY_PATTERNS:
        for m in re.finditer(pattern, blanked):
            calls.append((m.group().strip(), _line_of(blanked, m.start())))
    return calls


def python_try_spans(tree: ast.AST) -> list[tuple[int, int]]:
    spans = []
    for node in ast.walk(tree):
        if isinstance(node, ast.Try):
            # Only the `try:` body itself is "protected" -- except/finally
            # bodies are the handling, not the guarded code.
            if node.handlers:
                end = node.handlers[0].lineno - 1
            elif node.finalbody:
                end = node.finalbody[0].lineno - 1
            else:
                end = getattr(node, "end_lineno", node.lineno)
            spans.append((node.lineno, max(end, node.lineno)))
    return spans


def python_risky_calls(tree: ast.AST) -> list[tuple[str, int]]:
    calls = []
    for node in ast.walk(tree):
        if isinstance(node, ast.Call):
            name = None
            if isinstance(node.func, ast.Name):
                name = node.func.id
            elif isinstance(node.func, ast.Attribute):
                name = node.func.attr
            if name in PYTHON_RISKY_CALLS:
                calls.append((name, node.lineno))
    return calls


def rate_robustness(ratio: float, risky_count: int) -> str:
    """Files with zero risky operations get "Hoch" -- nothing unguarded
    was found. Kept within the three official rating levels; the warnings
    column still flags this case as inconclusive rather than truly tested.
    """
    if risky_count == 0:
        return "High"
    if ratio >= ROBUSTNESS_HIGH_MIN:
        return "High"
    if ratio >= ROBUSTNESS_MEDIUM_MIN:
        return "Medium"
    return "Low"


def robustness_stats(file_path: str, language: str) -> tuple[int, int, float, str, list[str]]:
    warnings = []
    with open(file_path, encoding="utf8", errors="ignore") as f:
        source = f.read()

    if language == "py":
        try:
            tree = ast.parse(source)
        except SyntaxError as e:
            warnings.append(f"ast.parse failed ({e}); robustness not evaluated")
            return 0, 0, 0.0, "Low", warnings
        risky = python_risky_calls(tree)
        spans = python_try_spans(tree)
    else:
        risky = java_risky_calls(source)
        spans = java_try_spans(source)

    total = len(risky)
    covered = sum(1 for _, line in risky if any(s <= line <= e for s, e in spans))
    ratio = covered / total if total else 1.0
    rating = rate_robustness(ratio, total)

    if total == 0:
        warnings.append("no risky file/input/conversion operations detected; robustness rating is inconclusive")

    return total, covered, round(ratio, 3), rating, warnings


####################################################################################
# Per-file analysis
####################################################################################

def analyze_file(file_path: str) -> FileResult | None:
    language = "py" if file_path.endswith(".py") else "java"
    warnings: list[str] = []

    try:
        analysis = lizard.analyze_file(file_path)
    except Exception as e:
        print(f"  [skip] {file_path}: lizard failed ({e})", file=sys.stderr)
        return None

    try:
        avg_cc, max_cc, pct_low, maintainability = maintainability_stats(analysis)
    except Exception as e:
        print(f"  [warn] {file_path}: maintainability calc failed ({e})", file=sys.stderr)
        avg_cc = max_cc = pct_low = 0.0
        maintainability = "Low"

    try:
        avg_len, short_ratio, blank_ratio, consistency, readability, read_warnings = readability_stats(
            file_path, language, avg_cc
        )
        warnings.extend(read_warnings)
    except Exception as e:
        print(f"  [warn] {file_path}: readability calc failed ({e})", file=sys.stderr)
        avg_len = short_ratio = blank_ratio = consistency = 0.0
        readability = "Low"

    try:
        class_count = count_classes(file_path, language)
        function_count, avg_function_length, dominant_ratio, modularity = modularity_stats(analysis, class_count)
    except Exception as e:
        print(f"  [warn] {file_path}: modularity calc failed ({e})", file=sys.stderr)
        class_count = function_count = 0
        avg_function_length = 0.0
        dominant_ratio = 0.0
        modularity = "Low"

    try:
        risky_count, risky_covered, robustness_ratio, robustness, rob_warnings = robustness_stats(
            file_path, language
        )
        warnings.extend(rob_warnings)
    except Exception as e:
        print(f"  [warn] {file_path}: robustness calc failed ({e})", file=sys.stderr)
        risky_count = risky_covered = 0
        robustness_ratio = 0.0
        robustness = "Low"

    return FileResult(
        path=file_path,
        language=language,
        avg_cc=round(avg_cc, 2),
        max_cc=round(max_cc, 2),
        pct_functions_low_maintainability=round(pct_low, 1),
        maintainability=maintainability,
        avg_identifier_length=round(avg_len, 2),
        short_identifier_ratio=round(short_ratio, 3),
        blank_line_ratio=round(blank_ratio, 3),
        naming_consistency_ratio=round(consistency, 3),
        readability=readability,
        function_count=function_count,
        class_count=class_count,
        avg_function_length=round(avg_function_length, 1),
        modularity_dominant_function_ratio=round(dominant_ratio, 3),
        modularity=modularity,
        risky_operation_count=risky_count,
        risky_operations_covered=risky_covered,
        robustness_coverage_ratio=robustness_ratio,
        robustness=robustness,
        warnings=warnings,
    )


####################################################################################
# Main
####################################################################################

def main():
    parser = argparse.ArgumentParser(description="Analyze .py/.java files for Wartbarkeit, Lesbarkeit, Modularitaet.")
    parser.add_argument("root", nargs="?", default=".", help="Folder to scan (default: current directory)")
    parser.add_argument("-o", "--output", default="code_analysis", help="Output file basename (default: code_analysis)")
    args = parser.parse_args()

    files = find_source_files(args.root)
    if not files:
        print(f"No .py or .java files found under '{args.root}'.")
        return

    print(f"Found {len(files)} source file(s). Analyzing...\n")

    results = []
    for file_path in files:
        result = analyze_file(file_path)
        if result is not None:
            results.append(result)

    if not results:
        print("No files could be analyzed.")
        return

    df = pd.DataFrame([r.__dict__ for r in results])
    df["warnings"] = df["warnings"].apply(lambda w: "; ".join(w) if w else "")

    csv_path = f"{args.output}.csv"
    txt_path = f"{args.output}.txt"

    df.to_csv(csv_path, index=False)

    with open(txt_path, "w", encoding="utf-8") as f:
        f.write("Code Analysis Report\n")
        f.write("=" * 80 + "\n\n")
        for r in results:
            f.write("-" * 80 + "\n")
            for key, value in r.__dict__.items():
                if key == "warnings" and not value:
                    continue
                f.write(f"{key}: {value}\n")
            f.write("\n")

        f.write("=" * 80 + "\n")
        f.write("Summary\n")
        f.write("=" * 80 + "\n")
        for dimension in ("maintainability", "readability", "modularity", "robustness"):
            counts = df[dimension].value_counts().to_dict()
            f.write(f"{dimension.capitalize()}: {counts}\n")

    # Compact table with just the Hoch/Mittel/Gering ratings, no raw metrics.
    rating_de = {
        "High": "Hoch",
        "Medium": "Mittel",
        "Low": "Gering",
    }
    ratings_path = f"{args.output}_ratings.txt"

    header = ("Datei", "Wartbarkeit", "Lesbarkeit", "Modularitaet", "Robustheit")
    rows = [
        (
            r.path,
            rating_de.get(r.maintainability, r.maintainability),
            rating_de.get(r.readability, r.readability),
            rating_de.get(r.modularity, r.modularity),
            rating_de.get(r.robustness, r.robustness),
        )
        for r in results
    ]

    col_widths = [
        max(len(header[i]), max((len(row[i]) for row in rows), default=0))
        for i in range(len(header))
    ]

    def fmt_row(row: tuple[str, ...]) -> str:
        return "  ".join(cell.ljust(col_widths[i]) for i, cell in enumerate(row))

    with open(ratings_path, "w", encoding="utf-8") as f:
        f.write(fmt_row(header) + "\n")
        f.write("  ".join("-" * w for w in col_widths) + "\n")
        for row in rows:
            f.write(fmt_row(row) + "\n")

    for r in results:
        print("-" * 80)
        for key, value in r.__dict__.items():
            if key == "warnings" and not value:
                continue
            print(f"{key}: {value}")

    print(f"\nSaved detailed CSV to {csv_path}")
    print(f"Saved text report to {txt_path}")
    print(f"Saved ratings-only table to {ratings_path}")


if __name__ == "__main__":
    main()