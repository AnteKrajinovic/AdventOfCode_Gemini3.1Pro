import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Day8Part2 {

    static class Point {
        int r, c;

        Point(int r, int c) {
            this.r = r;
            this.c = c;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Point point = (Point) o;
            return r == point.r && c == point.c;
        }

        @Override
        public int hashCode() {
            return Objects.hash(r, c);
        }
    }

    private static int gcd(int a, int b) {
        if (b == 0) return Math.abs(a);
        return gcd(b, a % b);
    }

    public static void main(String[] args) {
        String input = """
....................................8.............
..................E...............................
.................................g................
...........................................l...b..
..C...........s..............8..........b.........
..................3..1........................b...
............N....3.....................1.....b....
.....................N.....8....1..............2..
..q....................................P..........
......................N...........................
...........E.................................l....
.............S.....c.............T..2v............
.........w....E........q............L.....P.....l.
........w..............................a...V......
...........t..................v..V................
.....w.C............................V....4.....L..
........................................I.n..T....
.....E.5..C...8....3..q...........................
...............s..0...A........W...........a....T.
...............A................vPT...L..W..e.4...
...........Cw..................2.....G.p.....4....
....S........q........s.............a.............
S.............c......e....................V.......
......5...........................................
....5.............................................
...........................I............g.........
...............c.........A........................
.................s.............G.............etg..
.........5...L.........f...v......W...............
............................0.W.....I........t....
..................................................
...................f...........Q.0................
..............1m9.f..........0........3.........F.
..f...9................B..........................
...........S...........................F......e...
........c.............n.....Q.....................
.....N...............B............g..7....t.......
..........B.........P.......G.....................
..m...........................Q...................
.............m.....................p...........F..
.....M..B......Q..i.....................7.4.......
............M..................7..................
...........n......................................
................................p.....6.F.7.......
..........M...........p.........6.................
.M............i...................................
..............................G...................
..............li.......................6..........
.....9.....................i...6..................
.....n.............................9..............""";

        String[] grid = input.split("\n");
        int rows = grid.length;
        int cols = grid[0].trim().length();

        Map<Character, List<Point>> antennas = new HashMap<>();

        for (int r = 0; r < rows; r++) {
            String line = grid[r].trim();
            for (int c = 0; c < line.length(); c++) {
                char ch = line.charAt(c);
                if (ch != '.') {
                    antennas.computeIfAbsent(ch, k -> new ArrayList<>()).add(new Point(r, c));
                }
            }
        }

        Set<Point> antinodes = new HashSet<>();

        for (List<Point> points : antennas.values()) {
            if (points.size() < 2) continue; // Needs at least 2 to form an antinode line

            for (int i = 0; i < points.size(); i++) {
                for (int j = i + 1; j < points.size(); j++) {
                    Point p1 = points.get(i);
                    Point p2 = points.get(j);

                    int dr = p2.r - p1.r;
                    int dc = p2.c - p1.c;
                    
                    // Reduce the vector mathematically by their greatest common divisor
                    int g = gcd(dr, dc);
                    int stepR = dr / g;
                    int stepC = dc / g;

                    // Traverse backwards from p1
                    int curR = p1.r;
                    int curC = p1.c;
                    while (curR >= 0 && curR < rows && curC >= 0 && curC < cols) {
                        antinodes.add(new Point(curR, curC));
                        curR -= stepR;
                        curC -= stepC;
                    }

                    // Traverse forwards from p1
                    curR = p1.r + stepR;
                    curC = p1.c + stepC;
                    while (curR >= 0 && curR < rows && curC >= 0 && curC < cols) {
                        antinodes.add(new Point(curR, curC));
                        curR += stepR;
                        curC += stepC;
                    }
                }
            }
        }

        System.out.println("Part 2: " + antinodes.size());
    }
}