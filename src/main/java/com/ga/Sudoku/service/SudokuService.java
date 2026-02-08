package com.ga.Sudoku.service;

import com.ga.Sudoku.model.Sudoku;
import com.ga.Sudoku.model.SudokuCell;
import com.ga.Sudoku.exception.SudokuFileNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Service
@RequiredArgsConstructor
public class SudokuService {

    private final ObjectMapper objectMapper;

    public Sudoku loadPuzzle(String filePath)
            throws SudokuFileNotFoundException, IOException {

        File file = new File(filePath);
        if (!file.exists()) {
            throw new SudokuFileNotFoundException(filePath);
        }

        Sudoku sudoku = objectMapper.readValue(file, Sudoku.class);
        log.info("Puzzle loaded from: {}", filePath);
        return sudoku;
    }

    /**
     * Save solution as JSON
     */
    public void saveSolution(Sudoku sudoku, String filePath) throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(filePath), sudoku);
        log.info("Solution saved to: {}", filePath);
    }

    /**
     * Save formatted text version of the solution
     */
    public void saveFormattedSolution(Sudoku sudoku, String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        SudokuCell[][] board = sudoku.getBoard();


        content.append("\t\t").append(sudoku.getPuzzleName()).append(" - SOLVED\n\n");


        for (int row = 0; row < Sudoku.GRID_SIZE; row++) {
            // Add horizontal separator every 3 rows
            if (row % 3 == 0 && row != 0) {
                content.append("----------------------------------\n");
            }

            for (int col = 0; col < Sudoku.GRID_SIZE; col++) {
                // Add vertical separator every 3 columns
                if (col % 3 == 0 && col != 0) {
                    content.append(" | ");
                }
                content.append(board[row][col].getValue()).append("  ");
            }
            content.append("\n");
        }


        Files.writeString(Path.of(filePath), content.toString());
        log.info("Formatted solution saved to: {}", filePath);
    }

    public void printBoard(Sudoku sudoku) {
        System.out.println("\n\t\t" + sudoku.getPuzzleName());
        SudokuCell[][] board = sudoku.getBoard();

        for (int row = 0; row < Sudoku.GRID_SIZE; row++) {
            if (row % 3 == 0 && row != 0) {
                System.out.println("----------------------------------");
            }

            for (int col = 0; col < Sudoku.GRID_SIZE; col++) {
                if (col % 3 == 0 && col != 0) {
                    System.out.print(" | ");
                }
                System.out.print(board[row][col].getValue() + "  ");
            }
            System.out.println();
        }
        System.out.println();
    }
}