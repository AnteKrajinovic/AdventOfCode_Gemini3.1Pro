import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class part1 {
    public static void main(String[] args) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("input.txt"));
            List<int[]> locks = new ArrayList<>();
            List<int[]> keys = new ArrayList<>();

            List<String> currentBlock = new ArrayList<>();
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    if (!currentBlock.isEmpty()) {
                        processBlock(currentBlock, locks, keys);
                        currentBlock.clear();
                    }
                } else {
                    currentBlock.add(line);
                }
            }
            if (!currentBlock.isEmpty()) {
                processBlock(currentBlock, locks, keys);
            }

            int validPairs = 0;
            for (int[] lock : locks) {
                for (int[] key : keys) {
                    boolean fits = true;
                    for (int i = 0; i < 5; i++) {
                        if (lock[i] + key[i] > 5) {
                            fits = false;
                            break;
                        }
                    }
                    if (fits) {
                        validPairs++;
                    }
                }
            }

            System.out.println("Unique lock/key pairs that fit together: " + validPairs);

        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }

    private static void processBlock(List<String> block, List<int[]> locks, List<int[]> keys) {
        int[] heights = new int[5];
        // Calculate the height by counting '#' in each column and subtracting 1
        for (int row = 0; row < block.size(); row++) {
            String line = block.get(row);
            for (int col = 0; col < 5; col++) {
                if (line.charAt(col) == '#') {
                    heights[col]++;
                }
            }
        }
        for (int col = 0; col < 5; col++) {
            heights[col]--;
        }

        // A lock has the top row completely filled.
        if (block.get(0).equals("#####")) {
            locks.add(heights);
        } else {
            keys.add(heights);
        }
    }
}