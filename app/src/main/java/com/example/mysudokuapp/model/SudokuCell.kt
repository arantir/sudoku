package com.example.mysudokuapp.model
data class SudokuCell(
    val row: Int,
    val col: Int,
    var value: Int? = null,
    val isFixed: Boolean = false
)