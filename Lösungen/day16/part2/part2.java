import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

public class part2 {

    static class State implements Comparable<State> {
        int r, c, dir, score;

        public State(int r, int c, int dir, int score) {
            this.r = r;
            this.c = c;
            this.dir = dir;
            this.score = score;
        }

        @Override
        public int compareTo(State other) {
            return Integer.compare(this.score, other.score);
        }
    }

    static class Node {
        int r, c, dir;

        public Node(int r, int c, int dir) {
            this.r = r;
            this.c = c;
            this.dir = dir;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Node node = (Node) o;
            return r == node.r && c == node.c && dir == node.dir;
        }

        @Override
        public int hashCode() {
            return Objects.hash(r, c, dir);
        }
    }

    public static void main(String[] args) {
        List<String> map = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader("input.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    map.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
            return;
        }
        
        int rows = map.size();
        int cols = map.get(0).length();
        
        int startR = -1, startC = -1;
        int endR = -1, endC = -1;
        
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (map.get(r).charAt(c) == 'S') {
                    startR = r;
                    startC = c;
                } else if (map.get(r).charAt(c) == 'E') {
                    endR = r;
                    endC = c;
                }
            }
        }
        
        // Directions: 0 = East, 1 = South, 2 = West, 3 = North
        int[] dr = {0, 1, 0, -1};
        int[] dc = {1, 0, -1, 0};
        
        PriorityQueue<State> pq = new PriorityQueue<>();
        pq.add(new State(startR, startC, 0, 0));
        
        // dist[row][col][direction]
        int[][][] dist = new int[rows][cols][4];
        for (int[][] row : dist) {
            for (int[] val : row) {
                Arrays.fill(val, Integer.MAX_VALUE);
            }
        }
        dist[startR][startC][0] = 0;
        
        // 1. Run Dijkstra's to populate shortest distances to all states
        while (!pq.isEmpty()) {
            State curr = pq.poll();
            
            if (curr.score > dist[curr.r][curr.c][curr.dir]) {
                continue;
            }
            
            // Move forward
            int nr = curr.r + dr[curr.dir];
            int nc = curr.c + dc[curr.dir];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && map.get(nr).charAt(nc) != '#') {
                if (curr.score + 1 < dist[nr][nc][curr.dir]) {
                    dist[nr][nc][curr.dir] = curr.score + 1;
                    pq.add(new State(nr, nc, curr.dir, curr.score + 1));
                }
            }
            
            // Turn clockwise
            int ndirRight = (curr.dir + 1) % 4;
            if (curr.score + 1000 < dist[curr.r][curr.c][ndirRight]) {
                dist[curr.r][curr.c][ndirRight] = curr.score + 1000;
                pq.add(new State(curr.r, curr.c, ndirRight, curr.score + 1000));
            }
            
            // Turn counterclockwise
            int ndirLeft = (curr.dir + 3) % 4;
            if (curr.score + 1000 < dist[curr.r][curr.c][ndirLeft]) {
                dist[curr.r][curr.c][ndirLeft] = curr.score + 1000;
                pq.add(new State(curr.r, curr.c, ndirLeft, curr.score + 1000));
            }
        }
        
        // Find the absolute lowest score to reach E in any direction
        int minScore = Integer.MAX_VALUE;
        for (int d = 0; d < 4; d++) {
            minScore = Math.min(minScore, dist[endR][endC][d]);
        }
        
        System.out.println("The lowest possible score is: " + minScore);
        
        // 2. Backtrack from the end states that achieved the minimum score
        Queue<Node> queue = new LinkedList<>();
        Set<Node> visitedStates = new HashSet<>();
        
        for (int d = 0; d < 4; d++) {
            if (dist[endR][endC][d] == minScore) {
                Node n = new Node(endR, endC, d);
                queue.add(n);
                visitedStates.add(n);
            }
        }
        
        // Set to store solely the row,col coordinate strings of the tiles that are part of standard paths
        Set<String> bestPathTiles = new HashSet<>();
        
        while (!queue.isEmpty()) {
            Node curr = queue.poll();
            bestPathTiles.add(curr.r + "," + curr.c); // Extract just the location
            
            int r = curr.r;
            int c = curr.c;
            int d = curr.dir;
            int currentScore = dist[r][c][d];
            
            // Check if we arrived here by moving forward
            // (Reversing a forward move means moving locally backwards relative to the facing direction)
            int prevR = r - dr[d];
            int prevC = c - dc[d];
            if (prevR >= 0 && prevR < rows && prevC >= 0 && prevC < cols) {
                if (dist[prevR][prevC][d] == currentScore - 1) {
                    Node prevNode = new Node(prevR, prevC, d);
                    if (visitedStates.add(prevNode)) {
                        queue.add(prevNode);
                    }
                }
            }
            
            // Check if we arrived here by turning (which would cost 1000)
            int prevDirRight = (d + 1) % 4; // Turning backwards logic
            if (dist[r][c][prevDirRight] == currentScore - 1000) {
                Node prevNode = new Node(r, c, prevDirRight);
                if (visitedStates.add(prevNode)) {
                    queue.add(prevNode);
                }
            }
            
            int prevDirLeft = (d + 3) % 4;
            if (dist[r][c][prevDirLeft] == currentScore - 1000) {
                Node prevNode = new Node(r, c, prevDirLeft);
                if (visitedStates.add(prevNode)) {
                    queue.add(prevNode);
                }
            }
        }
        
        System.out.println("Tiles part of at least one best path: " + bestPathTiles.size());
    }
}