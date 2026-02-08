package com.ga.Sudoku.dto;

import com.ga.Sudoku.model.Sudoku;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SolveResponse {
    private boolean success;
    private String message;
    private Sudoku puzzle;
}
