import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class pytojava {

    // Class to represent a position and direction
    static class PosDir {
        int r, c, dir;

        public PosDir(int r, int c, int dir) {
            this.r = r;
            this.c = c;
            this.dir = dir;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            PosDir posDir = (PosDir) o;
            return r == posDir.r && c == posDir.c && dir == posDir.dir;
        }

        @Override
        public int hashCode() {
            return Objects.hash(r, c, dir);
        }
    }

    // Class for elements in Priority Queue
    static class Node implements Comparable<Node> {
        int cost;
        PosDir pd;

        public Node(int cost, PosDir pd) {
            this.cost = cost;
            this.pd = pd;
        }

        @Override
        public int compareTo(Node o) {
            return Integer.compare(this.cost, o.cost);
        }
    }

    public static void main(String[] args) {
        List<String> grid;
        try {
            grid = Files.readAllLines(Paths.get("input.txt"));
        } catch (IOException e) {
            System.out.println("Error reading input.txt: " + e.getMessage());
            return;
        }

        grid.removeIf(String::isEmpty);
        int R = grid.size();
        if (R == 0) return;
        int C = grid.get(0).length();

        int startR = -1, startC = -1;
        int endR = -1, endC = -1;

        for (int r = 0; r < R; r++) {
            for (int c = 0; c < C; c++) {
                char ch = grid.get(r).charAt(c);
                if (ch == 'S') {
                    startR = r;
                    startC = c;
                } else if (ch == 'E') {
                    endR = r;
                    endC = c;
                }
            }
        }

        // Directions list represents: 0: East, 1: South, 2: West, 3: North
        int[] dr = {0, 1, 0, -1};
        int[] dc = {1, 0, -1, 0};

        int[][][] dist = new int[R][C][4];
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < C; j++) {
                Arrays.fill(dist[i][j], Integer.MAX_VALUE);
            }
        }

        @SuppressWarnings("unchecked")
        List<PosDir>[][][] preds = new ArrayList[R][C][4];
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < C; j++) {
                for (int k = 0; k < 4; k++) {
                    preds[i][j][k] = new ArrayList<>();
                }
            }
        }

        PriorityQueue<Node> pq = new PriorityQueue<>();
        PosDir startPd = new PosDir(startR, startC, 0);
        pq.add(new Node(0, startPd));
        dist[startR][startC][0] = 0;

        int minCostEnd = Integer.MAX_VALUE;

        while (!pq.isEmpty()) {
            Node curr = pq.poll();
            int r = curr.pd.r;
            int c = curr.pd.c;
            int d = curr.pd.dir;
            int cost = curr.cost;

            if (cost > dist[r][c][d]) {
                continue;
            }

            if (r == endR && c == endC) {
                if (cost < minCostEnd) {
                    minCostEnd = cost;
                }
                continue;
            }

            PosDir prev = new PosDir(r, c, d);

            // Action 1: Move forward
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr >= 0 && nr < R && nc >= 0 && nc < C && grid.get(nr).charAt(nc) != '#') {
                int ncost = cost + 1;
                if (ncost < dist[nr][nc][d]) {
                    dist[nr][nc][d] = ncost;
                    preds[nr][nc][d].clear();
                    preds[nr][nc][d].add(prev);
                    pq.add(new Node(ncost, new PosDir(nr, nc, d)));
                } else if (ncost == dist[nr][nc][d]) {
                    preds[nr][nc][d].add(prev);
                }
            }

            // Action 2: Turn clockwise
            int ndClockwise = (d + 1) % 4;
            int costClockwise = cost + 1000;
            if (costClockwise < dist[r][c][ndClockwise]) {
                dist[r][c][ndClockwise] = costClockwise;
                preds[r][c][ndClockwise].clear();
                preds[r][c][ndClockwise].add(prev);
                pq.add(new Node(costClockwise, new PosDir(r, c, ndClockwise)));
            } else if (costClockwise == dist[r][c][ndClockwise]) {
                preds[r][c][ndClockwise].add(prev);
            }

            // Action 3: Turn counter-clockwise
            int ndCounter = (d + 3) % 4;
            int costCounter = cost + 1000;
            if (costCounter < dist[r][c][ndCounter]) {
                dist[r][c][ndCounter] = costCounter;
                preds[r][c][ndCounter].clear();
                preds[r][c][ndCounter].add(prev);
                pq.add(new Node(costCounter, new PosDir(r, c, ndCounter)));
            } else if (costCounter == dist[r][c][ndCounter]) {
                preds[r][c][ndCounter].add(prev);
            }
        }

        // Backtrack to find all best tiles
        Set<String> bestTiles = new HashSet<>();
        Queue<PosDir> queue = new LinkedList<>();
        Set<PosDir> visitedStates = new HashSet<>();

        // Start backtracking from all directions that achieved the minimum score at the end
        for (int d = 0; d < 4; d++) {
            if (dist[endR][endC][d] == minCostEnd) {
                PosDir epd = new PosDir(endR, endC, d);
                queue.add(epd);
                visitedStates.add(epd);
            }
        }

        while (!queue.isEmpty()) {
            PosDir curr = queue.poll();
            bestTiles.add(curr.r + "," + curr.c); // Keep track of unique tiles

            for (PosDir prev : preds[curr.r][curr.c][curr.dir]) {
                if (!visitedStates.contains(prev)) {
                    visitedStates.add(prev);
                    queue.add(prev);
                }
            }
        }

        System.out.println("Tiles part of at least one best path: " + bestTiles.size());
    }
}