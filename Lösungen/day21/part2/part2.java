import java.util.*;

public class part2 {

    static final char[][] NUMPAD = {
            {'7', '8', '9'},
            {'4', '5', '6'},
            {'1', '2', '3'},
            {' ', '0', 'A'}
    };

    static final char[][] DIRPAD = {
            {' ', '^', 'A'},
            {'<', 'v', '>'}
    };

    static class State {
        char start, end;
        int depth;

        State(char start, char end, int depth) {
            this.start = start;
            this.end = end;
            this.depth = depth;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof State)) return false;
            State state = (State) o;
            return start == state.start && end == state.end && depth == state.depth;
        }

        @Override
        public int hashCode() {
            return Objects.hash(start, end, depth);
        }
    }

    // Memoization map to prevent exponential overlapping calculations
    static Map<State, Long> memo = new HashMap<>();

    public static void main(String[] args) {
        String[] codes = { "382A", "176A", "463A", "083A", "789A" };
        long totalComplexity = 0;

        for (String code : codes) {
            // Depth 26: 1 Numeric Keypad + 25 Directional Keypads
            long length = getSequenceCost(code, 26, true);
            
            // Extract the numeric value ignoring leading zeros
            long numericValue = Long.parseLong(code.substring(0, code.length() - 1));
            
            System.out.println(code + ": " + length + " * " + numericValue);
            totalComplexity += length * numericValue;
        }

        System.out.println("Total Complexity: " + totalComplexity);
    }

    static long getSequenceCost(String sequence, int depth, boolean isNumPad) {
        long totalCost = 0;
        char currentPos = 'A'; // Robots always start pointing at 'A'
        for (char nextChar : sequence.toCharArray()) {
            totalCost += getCost(currentPos, nextChar, depth, isNumPad);
            currentPos = nextChar;
        }
        return totalCost;
    }

    static long getCost(char start, char end, int depth, boolean isNumPad) {
        // At depth 0 (user physical typing), a single button press costs 1 unit
        if (depth == 0) {
            return 1;
        }
        
        State state = new State(start, end, depth);
        if (memo.containsKey(state)) {
            return memo.get(state);
        }

        char[][] pad = isNumPad ? NUMPAD : DIRPAD;
        List<String> paths = getShortestPaths(pad, start, end);

        long minCost = Long.MAX_VALUE;
        for (String path : paths) {
            long cost = getSequenceCost(path, depth - 1, false);
            minCost = Math.min(minCost, cost);
        }

        memo.put(state, minCost);
        return minCost;
    }

    static List<String> getShortestPaths(char[][] pad, char start, char end) {
        int[] startPos = findPosition(pad, start);
        int[] endPos = findPosition(pad, end);
        int[] spacePos = findPosition(pad, ' ');

        List<String> paths = new ArrayList<>();
        StringBuilder currentPath = new StringBuilder();
        generatePaths(startPos, endPos, spacePos, currentPath, paths);
        return paths;
    }

    static void generatePaths(int[] current, int[] target, int[] space, StringBuilder path, List<String> paths) {
        // Stop and confirm path if we've arrived at the target button
        if (current[0] == target[0] && current[1] == target[1]) {
            paths.add(path.toString() + "A"); // Must press 'A' at the end to trigger the action
            return;
        }

        // If the robot accidentally points at the empty gap, discard this path immediately
        if (current[0] == space[0] && current[1] == space[1]) {
            return;
        }

        // Try moving horizontally
        if (current[1] != target[1]) {
            int step = current[1] < target[1] ? 1 : -1;
            char dir = step == 1 ? '>' : '<';
            path.append(dir);
            generatePaths(new int[]{current[0], current[1] + step}, target, space, path, paths);
            path.deleteCharAt(path.length() - 1);
        }

        // Try moving vertically
        if (current[0] != target[0]) {
            int step = current[0] < target[0] ? 1 : -1;
            char dir = step == 1 ? 'v' : '^';
            path.append(dir);
            generatePaths(new int[]{current[0] + step, current[1]}, target, space, path, paths);
            path.deleteCharAt(path.length() - 1);
        }
    }

    static int[] findPosition(char[][] pad, char c) {
        for (int r = 0; r < pad.length; r++) {
            for (int cIdx = 0; cIdx < pad[r].length; cIdx++) {
                if (pad[r][cIdx] == c) {
                    return new int[]{r, cIdx};
                }
            }
        }
        throw new IllegalArgumentException("Character not found: " + c);
    }
}