import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.PriorityQueue;

public class pytojava {
    
    // Custom class to store the state in the PriorityQueue
    static class State implements Comparable<State> {
        int cost, r, c, dir;

        public State(int cost, int r, int c, int dir) {
            this.cost = cost;
            this.r = r;
            this.c = c;
            this.dir = dir;
        }

        @Override
        public int compareTo(State other) {
            return Integer.compare(this.cost, other.cost);
        }
    }

    public static void main(String[] args) {
        List<String> grid;
        try {
            // Read all lines from input.txt located in the same directory
            grid = Files.readAllLines(Paths.get("input.txt"));
        } catch (IOException e) {
            System.out.println("Error reading input.txt: " + e.getMessage());
            return;
        }

        // Remove any trailing empty lines read from the file
        grid.removeIf(String::isEmpty);

        int R = grid.size();
        if (R == 0) return;
        int C = grid.get(0).length();

        int startR = -1, startC = -1;
        int endR = -1, endC = -1;

        // Find Start and End positions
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

        // Directions: 0: East, 1: South, 2: West, 3: North
        int[] dr = {0, 1, 0, -1};
        int[] dc = {1, 0, -1, 0};

        PriorityQueue<State> pq = new PriorityQueue<>();
        pq.add(new State(0, startR, startC, 0)); // Start facing East (0)

        // Visited array [row][col][direction]
        boolean[][][] visited = new boolean[R][C][4];

        while (!pq.isEmpty()) {
            State curr = pq.poll();

            if (visited[curr.r][curr.c][curr.dir]) {
                continue;
            }
            visited[curr.r][curr.c][curr.dir] = true;

            // Reached the end
            if (curr.r == endR && curr.c == endC) {
                System.out.println("The lowest possible score is: " + curr.cost);
                return;
            }

            // Action 1: Move forward
            int nr = curr.r + dr[curr.dir];
            int nc = curr.c + dc[curr.dir];
            if (nr >= 0 && nr < R && nc >= 0 && nc < C && grid.get(nr).charAt(nc) != '#') {
                if (!visited[nr][nc][curr.dir]) {
                    pq.add(new State(curr.cost + 1, nr, nc, curr.dir));
                }
            }

            // Action 2: Turn clockwise
            int ndClockwise = (curr.dir + 1) % 4;
            if (!visited[curr.r][curr.c][ndClockwise]) {
                pq.add(new State(curr.cost + 1000, curr.r, curr.c, ndClockwise));
            }

            // Action 3: Turn counter-clockwise
            // Adding 3 and taking modulo 4 is equivalent to subtracting 1 in modulo arithmetic 
            int ndCounterClockwise = (curr.dir + 3) % 4; 
            if (!visited[curr.r][curr.c][ndCounterClockwise]) {
                pq.add(new State(curr.cost + 1000, curr.r, curr.c, ndCounterClockwise));
            }
        }
    }
}