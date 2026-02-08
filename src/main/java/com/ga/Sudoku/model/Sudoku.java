package com.ga.Sudoku.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;


@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Sudoku {
     public static final int GRID_SIZE = 9;
     public  static final int SUB_GRID_SIZE = 3;

    @JsonProperty("board")
    private SudokuCell[][] board;

    @JsonProperty("puzzleName")
    private String puzzleName;

    @JsonProperty("filePath")
    private String filePath;


    public Sudoku(String puzzleName, String filePath) {
        this.puzzleName = puzzleName;
        this.filePath = filePath;
        this.board = new SudokuCell[GRID_SIZE][GRID_SIZE];
        initializeBoard();
    }

    private void initializeBoard() {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                board[row][col] = new SudokuCell();
            }
        }
    }
}




