package com.ga.Sudoku.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SudokuCell {

    @JsonProperty("value")
    private int value;

    @JsonProperty("isFixed")
    private boolean isFixed;


    @JsonIgnore
    public boolean isEmpty() {
        return value == 0;
    }


    @JsonIgnore
    public boolean isFixed() {
        return isFixed;
    }
}