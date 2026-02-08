package com.ga.Sudoku.service;

import com.ga.Sudoku.model.Sudoku;
import com.ga.Sudoku.model.SudokuCell;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SudokuSolver {

    /**
     * Solves the Sudoku puzzle using backtracking algorithm
     * @param sudoku The Sudoku puzzle to solve
     * @return true if solved, false if unsolvable
     */
    public boolean solve(Sudoku sudoku) {
        log.info("Starting to solve Sudoku: {}", sudoku.getPuzzleName());
        boolean result = backtrack(sudoku.getBoard(), 0, 0);

        if (result) {
            log.info("Sudoku solved successfully!");
        } else {
            log.warn("Sudoku could not be solved!");
        }

        return result;
    }

    /**
     * Backtracking algorithm to solve Sudoku
     * @param board The Sudoku board
     * @param row Current row
     * @param col Current column
     * @return true if solution found
     */
    private boolean backtrack(SudokuCell[][] board, int row, int col) {
        // If we've reached the end of the board, puzzle is solved
        if (row == Sudoku.GRID_SIZE) {
            return true;
        }

        // Move to next row if we've reached end of current row
        if (col == Sudoku.GRID_SIZE) {
            return backtrack(board, row + 1, 0);
        }

        // Skip cells that are already filled (fixed/hints)
        if (board[row][col].isFixed() || board[row][col].getValue() != 0) {
            return backtrack(board, row, col + 1);
        }

        // Try values 1-9
        for (int num = 1; num <= 9; num++) {
            if (isValid(board, row, col, num)) {
                // Place the number
                board[row][col].setValue(num);

                // Recursively try to solve the rest
                if (backtrack(board, row, col + 1)) {
                    return true;
                }

                // Backtrack: remove the number if it didn't lead to solution
                board[row][col].setValue(0);
            }
        }

        // No valid number found, trigger backtracking
        return false;
    }

    /**
     * Check if placing a number is valid
     * @param board The Sudoku board
     * @param row Row index
     * @param col Column index
     * @param num Number to place (1-9)
     * @return true if valid placement
     */
    private boolean isValid(SudokuCell[][] board, int row, int col, int num) {
        // Check row
        if (!isValidInRow(board, row, num)) {
            return false;
        }

        // Check column
        if (!isValidInColumn(board, col, num)) {
            return false;
        }

        // Check 3x3 sub-grid
        if (!isValidInSubGrid(board, row, col, num)) {
            return false;
        }

        return true;
    }

    /**
     * Check if number already exists in the row
     * @param board The Sudoku board
     * @param row Row index
     * @param num Number to check
     * @return true if valid (number not in row)
     */
    private boolean isValidInRow(SudokuCell[][] board, int row, int num) {
        for (int col = 0; col < Sudoku.GRID_SIZE; col++) {
            if (board[row][col].getValue() == num) {
                return false;
            }
        }
        return true;
    }

    /**
     * Check if number already exists in the column
     * @param board The Sudoku board
     * @param col Column index
     * @param num Number to check
     * @return true if valid (number not in column)
     */
    private boolean isValidInColumn(SudokuCell[][] board, int col, int num) {
        for (int row = 0; row < Sudoku.GRID_SIZE; row++) {
            if (board[row][col].getValue() == num) {
                return false;
            }
        }
        return true;
    }

    /**
     * Check if number already exists in the 3x3 sub-grid
     * @param board The Sudoku board
     * @param row Row index of the cell
     * @param col Column index of the cell
     * @param num Number to check
     * @return true if valid (number not in sub-grid)
     */
    private boolean isValidInSubGrid(SudokuCell[][] board, int row, int col, int num) {
        // Find the starting position of the 3x3 sub-grid
        int subGridRowStart = (row / Sudoku.SUB_GRID_SIZE) * Sudoku.SUB_GRID_SIZE;
        int subGridColStart = (col / Sudoku.SUB_GRID_SIZE) * Sudoku.SUB_GRID_SIZE;

        // Check all cells in the 3x3 sub-grid
        for (int i = 0; i < Sudoku.SUB_GRID_SIZE; i++) {
            for (int j = 0; j < Sudoku.SUB_GRID_SIZE; j++) {
                int currentRow = subGridRowStart + i;
                int currentCol = subGridColStart + j;

                if (board[currentRow][currentCol].getValue() == num) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Check if the Sudoku puzzle is completely solved and valid
     * @param sudoku The Sudoku puzzle
     * @return true if completely solved
     */
    public boolean isSolved(Sudoku sudoku) {
        SudokuCell[][] board = sudoku.getBoard();

        for (int row = 0; row < Sudoku.GRID_SIZE; row++) {
            for (int col = 0; col < Sudoku.GRID_SIZE; col++) {
                int value = board[row][col].getValue();

                // Check if cell is empty
                if (value == 0) {
                    return false;
                }

                // Temporarily remove value to check validity
                board[row][col].setValue(0);
                boolean valid = isValid(board, row, col, value);
                board[row][col].setValue(value);

                if (!valid) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Count how many empty cells remain in the puzzle
     * @param sudoku The Sudoku puzzle
     * @return number of empty cells
     */
    public int countEmptyCells(Sudoku sudoku) {
        int count = 0;
        SudokuCell[][] board = sudoku.getBoard();

        for (int row = 0; row < Sudoku.GRID_SIZE; row++) {
            for (int col = 0; col < Sudoku.GRID_SIZE; col++) {
                if (board[row][col].getValue() == 0) {
                    count++;
                }
            }
        }
        return count;
    }
}