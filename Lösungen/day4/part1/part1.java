package day4.part1;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class part1 {
    public static void main(String[] args) {
        try {
            // 1. Read the word search grid from the input file
            // Make sure your input text is saved in a file named "input.txt" in the same folder
            List<String> lines = Files.readAllLines(Path.of("input.txt"));
            
            // Convert the list of strings into a 2D char array for easy coordinate access
            char[][] grid = new char[lines.size()][];
            for (int i = 0; i < lines.size(); i++) {
                grid[i] = lines.get(i).toCharArray();
            }

            int rows = grid.length;
            int cols = grid[0].length;
            String target = "XMAS";
            int count = 0;

            // Define the 8 possible directions (row offset, column offset)
            int[][] directions = {
                {0, 1},   // Right
                {0, -1},  // Left
                {1, 0},   // Down
                {-1, 0},  // Up
                {1, 1},   // Down-Right
                {1, -1},  // Down-Left
                {-1, 1},  // Up-Right
                {-1, -1}  // Up-Left
            };

            // 2. Iterate through every cell in the grid
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    // 3. From each cell, look in all 8 directions
                    for (int[] dir : directions) {
                        if (checkWord(grid, r, c, dir[0], dir[1], target)) {
                            count++;
                        }
                    }
                }
            }

            // 4. Print the final result
            System.out.println("Total XMAS count: " + count);

        } catch (IOException e) {
            System.err.println("Error reading the input file: " + e.getMessage());
        }
    }

    /**
     * Checks if the target word exists starting from (r, c) going in the direction (dr, dc).
     */
    private static boolean checkWord(char[][] grid, int r, int c, int dr, int dc, String target) {
        int rows = grid.length;
        int cols = grid[0].length;
        
        for (int i = 0; i < target.length(); i++) {
            // Calculate the coordinates of the next letter
            int nextR = r + (i * dr);
            int nextC = c + (i * dc);
            
            // Check if the coordinates are out of bounds
            if (nextR < 0 || nextR >= rows || nextC < 0 || nextC >= cols) {
                return false;
            }
            
            // Check if the character matches the target's character at this position
            if (grid[nextR][nextC] != target.charAt(i)) {
                return false;
            }
        }
        
        // If we made it through the loop, the entire word matches
        return true;
    }
}