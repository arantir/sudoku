package com.example.mysudokuapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.mysudokuapp.model.SudokuGame

class GameActivity : AppCompatActivity() {
    
    private lateinit var sudokuGame: SudokuGame
    private val cellViews = Array(9) { arrayOfNulls<TextView>(9) }
    private var selectedRow: Int = -1
    private var selectedCol: Int = -1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)
        
        initializeGame()
        setupCellViews()
        setupNumberButtons()
        setupControlButtons()
        updateUI()
    }
    
    private fun initializeGame() {
        sudokuGame = SudokuGame(9)
        sudokuGame.fillWithRandomNumbers()
    }
    
    private fun setupCellViews() {
        for (i in 0 until 9) {
            for (j in 0 until 9) {
                val cellView = findViewById<TextView>(
                    resources.getIdentifier("cell_${i}${j}", "id", packageName)
                )
                cellViews[i][j] = cellView
                
                cellView.setOnClickListener {
                    onCellClick(i, j)
                }
            }
        }
    }
    
    private fun setupNumberButtons() {
        for (number in 1..9) {
            val button = findViewById<Button>(
                resources.getIdentifier("number$number", "id", packageName)
            )
            button.setOnClickListener {
                onNumberClick(number)
            }
        }
        
        val clearButton = findViewById<Button>(R.id.clearButton)
        clearButton.setOnClickListener {
            onClearClick()
        }
    }
    
    //Назначаем обработчики нажатия кнопок верхней контрольной панели.
    private fun setupControlButtons() {
        val backButton = findViewById<Button>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        val checkButton = findViewById<Button>(R.id.checkButton)
        checkButton.setOnClickListener {
            onCheckButtonClick()
        }
        
        val refreshButton = findViewById<Button>(R.id.refreshButton)
        refreshButton.setOnClickListener {
            sudokuGame.fillWithRandomNumbers()
            selectedRow = -1
            selectedCol = -1
            updateUI()
        }
    }

    private fun onCheckButtonClick() {
        val isSolved = checkIfSolved()
        
        if (isSolved) {
            showMessage("Поздравляем! Судоку решено правильно!")
        } else {
            showMessage("Есть ошибки. Продолжайте решение!")
        }
    }

    private fun checkIfSolved(): Boolean {
        // Проверяем, все ли ячейки заполнены
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                if (sudokuGame.getCellValue(row, col) == null || sudokuGame.getCellValue(row, col) == 0) {
                    return false // Есть пустые ячейки
                }
            }
        }
        
        // Проверяем строки
        for (row in 0 until 9) {
            val seen = BooleanArray(10)
            for (col in 0 until 9) {
                val value = sudokuGame.getCellValue(row, col) ?: return false
                if (value !in 1..9 || seen[value]) {
                    return false
                }
                seen[value] = true
            }
        }
        
        // Проверяем столбцы
        for (col in 0 until 9) {
            val seen = BooleanArray(10)
            for (row in 0 until 9) {
                val value = sudokuGame.getCellValue(row, col) ?: return false
                if (value !in 1..9 || seen[value]) {
                    return false
                }
                seen[value] = true
            }
        }
        
        // Проверяем блоки 3x3
        for (blockRow in 0 until 3) {
            for (blockCol in 0 until 3) {
                val seen = BooleanArray(10)
                for (i in 0 until 3) {
                    for (j in 0 until 3) {
                        val row = blockRow * 3 + i
                        val col = blockCol * 3 + j
                        val value = sudokuGame.getCellValue(row, col) ?: return false
                        if (value !in 1..9 || seen[value]) {
                            return false
                        }
                        seen[value] = true
                    }
                }
            }
        }
        
        return true
    }
    
    private fun showMessage(message: String) {
        android.app.AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
    
    private fun onCellClick(row: Int, col: Int) {
        selectedRow = row
        selectedCol = col
        updateUI()
    }
    
    private fun onNumberClick(number: Int) {
        if (selectedRow != -1 && selectedCol != -1 && 
            !sudokuGame.isCellFixed(selectedRow, selectedCol)) {
            sudokuGame.setCellValue(selectedRow, selectedCol, number)
            updateUI()
        }
    }
    
    private fun onClearClick() {
        if (selectedRow != -1 && selectedCol != -1 && 
            !sudokuGame.isCellFixed(selectedRow, selectedCol)) {
            sudokuGame.setCellValue(selectedRow, selectedCol, null)
            updateUI()
        }
    }
    
    private fun updateUI() {
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                val cell = sudokuGame.getCell(row, col)
                val cellView = cellViews[row][col]
                
                cellView?.text = cell.value?.toString() ?: ""
                
                // Сбрасываем все стили
                //cellView?.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
                cellView?.setBackgroundColor(ContextCompat.getColor(this, R.color.cell_background))
                
                if (cell.isFixed) {
                    cellView?.setTextColor(ContextCompat.getColor(this, R.color.fixed_cell_color))
                    cellView?.isEnabled = true // Разрешаем выделение, но не изменение
                } else {
                    cellView?.setTextColor(ContextCompat.getColor(this, R.color.user_cell_color))
                    cellView?.isEnabled = true
                }
                
                // Выделяем выбранную ячейку
                if (row == selectedRow && col == selectedCol) {
                    cellView?.setBackgroundColor(ContextCompat.getColor(this, R.color.selected_cell_background))
                }
            }
        }
    }
}