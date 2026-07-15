import os
import re


def analyze_python_file(filepath):
    total_loc = 0
    comments_loc = 0
    effective_loc = 0
    method_loc = 0
    effective_method_loc = 0
    method_count = 0

    in_method = False
    method_indent = 0
    in_multiline_string = False
    quote_char = ""

    pending_method_lines = 0

    with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
        lines = f.readlines()
        total_loc = len(lines)

        for line in lines:
            stripped = line.strip()
            is_empty = not bool(stripped)
            is_comment_line = False
            is_code_line = False

            was_in_multiline = in_multiline_string

            # 1. Multiline-Strings tracken (können auch mitten in der Zeile beginnen)
            if not in_multiline_string:
                if '"""' in stripped and stripped.count('"""') % 2 != 0:
                    in_multiline_string = True
                    quote_char = '"""'
                elif "'''" in stripped and stripped.count("'''") % 2 != 0:
                    in_multiline_string = True
                    quote_char = "'''"
            else:
                if quote_char in stripped and stripped.count(quote_char) % 2 != 0:
                    in_multiline_string = False

            # 2. Prüfen, was für eine Art Code vorliegt
            if was_in_multiline or in_multiline_string:
                # Text innerhalb von Strings wird zu Code (oder Metadaten) gezählt
                is_code_line = True
            else:
                if is_empty:
                    pass
                elif stripped.startswith('#'):
                    is_comment_line = True
                else:
                    is_code_line = True

            # Globale Metriken
            if is_comment_line:
                comments_loc += 1
            if is_code_line:
                effective_loc += 1

            # 3. Methodenauswertung (mit sicherem Ignorieren der Einrückung in Strings)
            current_indent = len(line) - len(line.lstrip())

            if is_code_line:
                if stripped.startswith("def ") and not was_in_multiline:
                    if in_method:
                        method_loc += pending_method_lines
                    method_count += 1
                    in_method = True
                    method_indent = current_indent
                    method_loc += 1
                    effective_method_loc += 1
                    pending_method_lines = 0
                elif in_method:
                    # Befinden wir uns in der Methode?
                    # Ja, wenn die Einrückung größer ist ODER wir gerade in einem String-Block stecken
                    if current_indent > method_indent or was_in_multiline or in_multiline_string:
                        method_loc += pending_method_lines + 1
                        effective_method_loc += 1
                        pending_method_lines = 0
                    else:
                        in_method = False
                        pending_method_lines = 0
            elif is_empty or is_comment_line:
                if in_method:
                    pending_method_lines += 1

    return total_loc, comments_loc, effective_loc, method_loc, effective_method_loc, method_count


def analyze_java_file(filepath):
    total_loc = 0
    comments_loc = 0
    effective_loc = 0
    method_loc = 0
    effective_method_loc = 0
    method_count = 0

    in_block_comment = False
    brace_depth = 0
    in_method = False
    method_brace_depth = 0

    method_pattern = re.compile(
        r'(public|protected|private|static|\s) +[\w\<\>\[\]]+\s+(\w+)\s*\([^\)]*\)\s*(\{?|[^;])')

    with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
        lines = f.readlines()
        total_loc = len(lines)

        for line in lines:
            stripped = line.strip()
            is_empty = False
            is_comment_line = False
            is_code_line = False

            if not stripped:
                is_empty = True
            elif in_block_comment:
                is_comment_line = True
                if '*/' in stripped:
                    in_block_comment = False
            elif stripped.startswith('/*'):
                is_comment_line = True
                in_block_comment = True
                if '*/' in stripped:
                    in_block_comment = False
            elif stripped.startswith('//'):
                is_comment_line = True
            else:
                is_code_line = True

            # Globale Metriken
            if is_comment_line:
                comments_loc += 1
            if is_code_line:
                effective_loc += 1

            if is_code_line:
                braces_opened = stripped.count('{')
                braces_closed = stripped.count('}')
                brace_depth += (braces_opened - braces_closed)

                if not in_method and method_pattern.search(stripped) and not stripped.endswith(';'):
                    if not "class " in stripped and not "interface " in stripped:
                        method_count += 1
                        in_method = True
                        method_brace_depth = brace_depth - braces_opened

                if in_method:
                    method_loc += 1
                    effective_method_loc += 1

                    if brace_depth <= method_brace_depth and '{' not in stripped:
                        if brace_depth <= method_brace_depth and braces_closed > 0:
                            in_method = False
            else:
                if in_method:
                    method_loc += 1

    return total_loc, comments_loc, effective_loc, method_loc, effective_method_loc, method_count


def scan_directory(directory):
    file_stats = {}

    for root, dirs, files in os.walk(directory):
        # Wenn wir uns in der obersten Ebene (dem Startordner) befinden
        if root == directory:
            # Ersetze die Liste der zu durchsuchenden Ordner durch solche, die mit 'day' beginnen
            dirs[:] = [d for d in dirs if d.lower().startswith('day')]

        for file in files:
            filepath = os.path.join(root, file)

            if file.endswith('.py'):
                stats = analyze_python_file(filepath)
            elif file.endswith('.java'):
                stats = analyze_java_file(filepath)
            else:
                continue

            file_stats[filepath] = {
                'total_loc': stats[0],
                'comments_loc': stats[1],
                'effective_loc': stats[2],
                'method_loc': stats[3],
                'effective_method_loc': stats[4],
                'method_count': stats[5]
            }

    return file_stats


if __name__ == "__main__":
    folder_path = input("Bitte den Pfad zum Ordner eingeben: ")
    output_file = input(
        "Bitte den Dateinamen für den Bericht eingeben (z.B. results.txt, Enter für 'loc_results.txt'): ")

    if not output_file.strip():
        output_file = "loc_results.txt"

    if os.path.exists(folder_path) and os.path.isdir(folder_path):
        print(f"\nStarte Analyse in: {folder_path}...")
        all_file_stats = scan_directory(folder_path)

        if not all_file_stats:
            print("Es wurden keine .py oder .java Dateien gefunden.")
        else:
            with open(output_file, 'w', encoding='utf-8') as f_out:
                for filepath, stats in all_file_stats.items():
                    f_out.write("=" * 70 + "\n")
                    f_out.write(f"DATEI: {filepath}\n")
                    f_out.write("-" * 70 + "\n")
                    f_out.write(
                        f"Gesamt Lines of Code (LOC):                     {stats['total_loc']}\n")
                    f_out.write(
                        f"LOC (Nur Kommentare):                           {stats['comments_loc']}\n")
                    f_out.write(
                        f"LOC (Code, ohne Kommentare/Leerzeilen):         {stats['effective_loc']}\n")
                    f_out.write(
                        f"LOC in Methoden (Alle Zeilen):                  {stats['method_loc']}\n")
                    f_out.write(
                        f"LOC in Methoden (ohne Kommentare/Leerzeilen):   {stats['effective_method_loc']}\n")
                    f_out.write(
                        f"Anzahl aller Methoden/Funktionen:               {stats['method_count']}\n")
                    f_out.write("=" * 70 + "\n\n")

            print(
                f"Analyse erfolgreich abgeschlossen. {len(all_file_stats)} Datei(en) analysiert.")
            print(f"Die Ergebnisse wurden in '{output_file}' gespeichert.")
    else:
        print("Ungültiger Pfad. Bitte stelle sicher, dass der Ordner existiert.")
