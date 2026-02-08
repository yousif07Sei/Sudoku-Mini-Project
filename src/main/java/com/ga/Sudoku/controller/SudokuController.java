package com.ga.Sudoku.controller;

import com.ga.Sudoku.model.Sudoku;
import com.ga.Sudoku.service.SudokuService;
import com.ga.Sudoku.service.SudokuSolver;
import com.ga.Sudoku.exception.SudokuFileNotFoundException;
import com.ga.Sudoku.dto.ApiResponse;
import com.ga.Sudoku.dto.SolveResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Slf4j
@RestController
@RequestMapping("/api/sudoku")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SudokuController {

    private final SudokuService sudokuService;
    private final SudokuSolver sudokuSolver;

    private static final String PUZZLE_DIR = "puzzles/";
    private static final String SOLUTION_DIR = "solutions/";

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Sudoku API is running!");
    }

    @GetMapping("/load/{filename}")
    public ResponseEntity<?> loadPuzzle(@PathVariable String filename) {
        try {
            String filePath = PUZZLE_DIR + filename;
            Sudoku sudoku = sudokuService.loadPuzzle(filePath);

            log.info("Puzzle loaded: {}", filename);
            return ResponseEntity.ok(sudoku);

        } catch (SudokuFileNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, e.getMessage(), null));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Error reading file: " + e.getMessage(), null));
        }
    }

    @PostMapping("/solve")
    public ResponseEntity<?> solvePuzzle(@RequestBody Sudoku sudoku) {
        try {
            boolean solved = sudokuSolver.solve(sudoku);

            if (solved) {
                return ResponseEntity.ok()
                        .body(new SolveResponse(true, "Puzzle solved successfully!", sudoku));
            } else {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                        .body(new SolveResponse(false, "Puzzle could not be solved", sudoku));
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Error solving puzzle: " + e.getMessage(), null));
        }
    }

    @PostMapping("/solve-file/{filename}")
    public ResponseEntity<?> solveFromFile(@PathVariable String filename) {
        try {
            Files.createDirectories(Paths.get(SOLUTION_DIR));

            String inputPath = PUZZLE_DIR + filename;
            String outputJsonPath = SOLUTION_DIR + filename.replace(".json", ".solution.json");
            String outputTxtPath = SOLUTION_DIR + filename.replace(".json", ".solution.txt");


            Sudoku sudoku = sudokuService.loadPuzzle(inputPath);


            System.out.println("ORIGINAL:");
            sudokuService.printBoard(sudoku);


            boolean solved = sudokuSolver.solve(sudoku);

            if (solved) {
                System.out.println("SOLVED:");
                sudokuService.printBoard(sudoku);


                sudokuService.saveSolution(sudoku, outputJsonPath);


                sudokuService.saveFormattedSolution(sudoku, outputTxtPath);

                return ResponseEntity.ok()
                        .body(new SolveResponse(true,
                                "Puzzle solved! JSON: " + outputJsonPath + ", Text: " + outputTxtPath,
                                sudoku));
            } else {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                        .body(new SolveResponse(false, "Puzzle could not be solved", sudoku));
            }

        } catch (SudokuFileNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, e.getMessage(), null));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Error: " + e.getMessage(), null));
        }
    }

    @PostMapping("/save")
    public ResponseEntity<?> savePuzzle(@RequestBody Sudoku sudoku,
                                        @RequestParam(required = false) String filename) {
        try {
            Files.createDirectories(Paths.get(SOLUTION_DIR));

            if (filename == null || filename.isEmpty()) {
                filename = "sudoku_" + System.currentTimeMillis() + ".json";
            }

            if (!filename.endsWith(".json")) {
                filename += ".json";
            }

            String outputPath = SOLUTION_DIR + filename;
            sudokuService.saveSolution(sudoku, outputPath);

            return ResponseEntity.ok()
                    .body(new ApiResponse(true, "Puzzle saved successfully to: " + outputPath, filename));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Error saving puzzle: " + e.getMessage(), null));
        }
    }
}
