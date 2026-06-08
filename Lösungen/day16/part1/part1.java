import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class part1 {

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
        // Start facing East (direction 0) with a score of 0
        pq.add(new State(startR, startC, 0, 0));
        
        // dist[row][col][direction]
        int[][][] dist = new int[rows][cols][4];
        for (int[][] row : dist) {
            for (int[] val : row) {
                Arrays.fill(val, Integer.MAX_VALUE);
            }
        }
        dist[startR][startC][0] = 0;
        
        while (!pq.isEmpty()) {
            State curr = pq.poll();
            
            // Reached the end tile
            if (curr.r == endR && curr.c == endC) {
                System.out.println("The lowest possible score is: " + curr.score);
                return;
            }
            
            if (curr.score > dist[curr.r][curr.c][curr.dir]) {
                continue;
            }
            
            // 1. Move forward (Cost: +1)
            int nr = curr.r + dr[curr.dir];
            int nc = curr.c + dc[curr.dir];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && map.get(nr).charAt(nc) != '#') {
                if (curr.score + 1 < dist[nr][nc][curr.dir]) {
                    dist[nr][nc][curr.dir] = curr.score + 1;
                    pq.add(new State(nr, nc, curr.dir, curr.score + 1));
                }
            }
            
            // 2. Rotate clockwise 90 degrees (Cost: +1000)
            int ndirRight = (curr.dir + 1) % 4;
            if (curr.score + 1000 < dist[curr.r][curr.c][ndirRight]) {
                dist[curr.r][curr.c][ndirRight] = curr.score + 1000;
                pq.add(new State(curr.r, curr.c, ndirRight, curr.score + 1000));
            }
            
            // 3. Rotate counterclockwise 90 degrees (Cost: +1000)
            int ndirLeft = (curr.dir + 3) % 4;
            if (curr.score + 1000 < dist[curr.r][curr.c][ndirLeft]) {
                dist[curr.r][curr.c][ndirLeft] = curr.score + 1000;
                pq.add(new State(curr.r, curr.c, ndirLeft, curr.score + 1000));
            }
        }
        
        // In case there is no path (won't happen for standard AOC puzzles)
        System.out.println("No path found.");
    }
}