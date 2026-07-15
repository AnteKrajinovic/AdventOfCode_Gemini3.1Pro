import re
from collections import defaultdict

# Regex zum Extrahieren der Zeilen aus der Tabelle
pattern = re.compile(
    r'2024\s*&\s*\d+\s*&\s*\d+\s*&\s*([A-Za-z]+)\s*&\s*(\d+)\s*&\s*(\d+)\s*&\s*(\d+)\s*\\\\')

data = defaultdict(lambda: {'count': 0, 'loc': 0, 'comments': 0, 'code': 0})

with open('tabelle.txt', 'r', encoding='utf-8') as f:
    for line in f:
        match = pattern.search(line)
        if match:
            sprache, loc, comments, code = match.groups()
            loc, comments, code = int(loc), int(comments), int(code)

            # 0-Werte und Ausreißer über 230 LOC ignorieren
            if loc == 0 or loc > 230:
                continue

            data[sprache]['count'] += 1
            data[sprache]['loc'] += loc
            data[sprache]['comments'] += comments
            data[sprache]['code'] += code

# LaTeX Tabellen-Header
print(r"""\begin{table}[H]
\centering
\small
\setlength{\tabcolsep}{3pt}
\caption{Durchschnittliche LOC-Auswertung pro Ansatz (Werte über 230 ignoriert)}
\label{tab:avg_loc_sprache}
\begin{tabularx}{\textwidth}{|p{2.5cm}|Y|Y|Y|}
\hline
\textbf{Sprache/Ansatz} & \textbf{$\varnothing$ LOC gesamt} & \textbf{$\varnothing$ Kommentare} & \textbf{$\varnothing$ LOC ohne Kommentare} \\
\hline""")

# Gewünschte Reihenfolge für die Ausgabe
reihenfolge = ['Python', 'Java', 'pytojava', 'javatopy']

for sprache in reihenfolge:
    if sprache in data:
        stats = data[sprache]
        count = stats['count']
        if count > 0:
            avg_loc = stats['loc'] / count
            avg_comments = stats['comments'] / count
            avg_code = stats['code'] / count

            # Formatierung auf 2 Nachkommastellen
            print(
                f"{sprache} & {avg_loc:.2f} & {avg_comments:.2f} & {avg_code:.2f} \\\\")
            print(r"\hline")

print(r"""\end{tabularx}
\end{table}""")
