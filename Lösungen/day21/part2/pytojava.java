import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class pytojava {
    
    record Point(int r, int c) {}
    
    static final Map<Character, Point> numKeypad = new HashMap<>();
    static final Point numGap = new Point(3, 0);
    
    static final Map<Character, Point> dirKeypad = new HashMap<>();
    static final Point dirGap = new Point(0, 0);
    
    static final Map<String, Long> memoDir = new HashMap<>();

    static {
        numKeypad.put('7', new Point(0, 0)); numKeypad.put('8', new Point(0, 1)); numKeypad.put('9', new Point(0, 2));
        numKeypad.put('4', new Point(1, 0)); numKeypad.put('5', new Point(1, 1)); numKeypad.put('6', new Point(1, 2));
        numKeypad.put('1', new Point(2, 0)); numKeypad.put('2', new Point(2, 1)); numKeypad.put('3', new Point(2, 2));
        numKeypad.put('0', new Point(3, 1)); numKeypad.put('A', new Point(3, 2));

        dirKeypad.put('^', new Point(0, 1)); dirKeypad.put('A', new Point(0, 2));
        dirKeypad.put('<', new Point(1, 0)); dirKeypad.put('v', new Point(1, 1)); dirKeypad.put('>', new Point(1, 2));
    }

    public static void main(String[] args) {
        try {
            solve();
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    static void solve() throws IOException {
        List<String> codes = Files.readAllLines(Paths.get("input.txt"));
        
        long ans = 0;
        for (String code : codes) {
            code = code.trim();
            if (code.isEmpty()) continue;
            
            // For part 2, there are 25 directional keypads robots are using
            long cost = getNumCost(code, 25);
            int numericPart = Integer.parseInt(code.substring(0, code.length() - 1));
            ans += cost * numericPart;
            System.out.println(code + ": " + cost + " * " + numericPart);
        }
        System.out.println(ans);
    }

    static void generatePaths(int r, int c, int targetR, int targetC, Point gap, String currentPath, List<String> validPaths) {
        if (r == gap.r() && c == gap.c()) {
            return; // Hit the gap, invalid path
        }
        if (r == targetR && c == targetC) {
            validPaths.add(currentPath);
            return;
        }
        
        // Move towards the target to generate all valid shortest path permutations
        if (r < targetR) generatePaths(r + 1, c, targetR, targetC, gap, currentPath + "v", validPaths);
        if (r > targetR) generatePaths(r - 1, c, targetR, targetC, gap, currentPath + "^", validPaths);
        if (c < targetC) generatePaths(r, c + 1, targetR, targetC, gap, currentPath + ">", validPaths);
        if (c > targetC) generatePaths(r, c - 1, targetR, targetC, gap, currentPath + "<", validPaths);
    }

    static long costDir(char start, char end, int depth) {
        String memoKey = start + "," + end + "," + depth;
        if (memoDir.containsKey(memoKey)) {
            return memoDir.get(memoKey);
        }
        
        Point s = dirKeypad.get(start);
        Point e = dirKeypad.get(end);
        List<String> paths = new ArrayList<>();
        generatePaths(s.r(), s.c(), e.r(), e.c(), dirGap, "", paths);
        
        if (depth == 1) {
            long minLen = Long.MAX_VALUE;
            for (String p : paths) {
                minLen = Math.min(minLen, p.length() + 1);
            }
            memoDir.put(memoKey, minLen);
            return minLen;
        }
        
        long ans = Long.MAX_VALUE;
        for (String p : paths) {
            String seq = p + "A";
            long curLen = 0;
            char prev = 'A';
            for (char move : seq.toCharArray()) {
                curLen += costDir(prev, move, depth - 1);
                prev = move;
            }
            ans = Math.min(ans, curLen);
        }
        memoDir.put(memoKey, ans);
        return ans;
    }

    static long getNumCost(String code, int depth) {
        long totalCost = 0;
        char prev = 'A';
        for (char ch : code.toCharArray()) {
            Point s = numKeypad.get(prev);
            Point e = numKeypad.get(ch);
            List<String> paths = new ArrayList<>();
            generatePaths(s.r(), s.c(), e.r(), e.c(), numGap, "", paths);
            
            long minCost = Long.MAX_VALUE;
            for (String p : paths) {
                String seq = p + "A";
                long curCost = 0;
                char prevDir = 'A';
                for (char move : seq.toCharArray()) {
                    curCost += costDir(prevDir, move, depth);
                    prevDir = move;
                }
                minCost = Math.min(minCost, curCost);
            }
            totalCost += minCost;
            prev = ch;
        }
        return totalCost;
    }
}