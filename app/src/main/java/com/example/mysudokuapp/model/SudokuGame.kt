package com.example.mysudokuapp.model
class SudokuGame(private val size: Int = 9) {
    private val grid = Array(size) { row ->
        Array(size) { col ->
            SudokuCell(row, col)
        }
    }
    
    // Заполнение случайными цифрами от 1 до 9
    fun fillWithRandomNumbersOld() {
        val random = java.util.Random()
        for (row in 0 until size) {
            for (col in 0 until size) {
                grid[row][col].value = random.nextInt(9) + 1 // числа от 1 до 9
            }
        }
    }
    
    // Получить значение ячейки
    fun getCellValue(row: Int, col: Int): Int? {
        return grid[row][col].value
    }
    
    // Установить значение ячейки
    fun setCellValue(row: Int, col: Int, value: Int?) {
        // Разрешаем изменять только незафиксированные ячейки
        if (!grid[row][col].isFixed) {
            grid[row][col] = SudokuCell(row, col, value, false)
        }
    }
    
    // Получить всю сетку (для отладки)
    fun getGrid(): Array<Array<SudokuCell>> {
        return grid
    }
    
    // Очистить поле
    fun clearGrid() {
        for (row in 0 until size) {
            for (col in 0 until size) {
                grid[row][col].value = null
            }
        }
    }

    fun getCell(row: Int, col: Int): SudokuCell {
        return grid[row][col]
    }

    fun isCellFixed(row: Int, col: Int): Boolean {
        return grid[row][col].isFixed
    }
    
    // Заполнение случайными цифрами по правилам судоку.
    fun fillWithRandomNumbers() {
        // Сначала очищаем сетку
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                grid[row][col] = SudokuCell(row, col, 0, false)
            }
        }
        
        // Заполняем диагольные блоки 3x3
        fillDiagonalBlocks()
        
        // Заполняем остальные клетки
        solveSudoku()
        
        // Для создания головоломки убираем некоторые цифры
        removeSomeNumbers()
    }

    // Заполняем диагольные блоки 3x3
    private fun fillDiagonalBlocks() {
        val random = java.util.Random()
        for (block in 0 until 3) {
            val startRow = block * 3
            val startCol = block * 3
            val numbers = (1..9).shuffled(random)
            
            var index = 0
            for (i in 0 until 3) {
                for (j in 0 until 3) {
                    grid[startRow + i][startCol + j].value = numbers[index++]
                }
            }
        }
    }

    // Заполняем остальные клетки
    private fun solveSudoku(): Boolean {
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                if (grid[row][col].value == 0) {
                    val numbers = (1..9).shuffled() // перемешиваем для случайности
                    for (num in numbers) {
                        if (isValidPlacement(row, col, num)) {
                            grid[row][col].value = num
                            
                            if (solveSudoku()) {
                                return true
                            }
                            
                            grid[row][col].value = 0 // откат
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    private fun isValidPlacement(row: Int, col: Int, num: Int): Boolean {
        // Проверка строки
        for (c in 0 until 9) {
            if (grid[row][c].value == num) return false
        }
        
        // Проверка столбца
        for (r in 0 until 9) {
            if (grid[r][col].value == num) return false
        }
        
        // Проверка блока 3x3
        val blockRow = (row / 3) * 3
        val blockCol = (col / 3) * 3
        for (r in blockRow until blockRow + 3) {
            for (c in blockCol until blockCol + 3) {
                if (grid[r][c].value == num) return false
            }
        }
        
        return true
    }

    // Для создания головоломки убираем некоторые цифры
    private fun removeSomeNumbers() {
        val random = java.util.Random()
        val cellsToRemove = 45 // сколько цифр будет удалено
        
        var removed = 0
        while (removed < cellsToRemove) {
            val row = random.nextInt(9)
            val col = random.nextInt(9)
            if (grid[row][col].value != 0) {
                grid[row][col].value = 0
                removed++
            }
        }

        // Помечаем все непустые ячейки как фиксированные
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                if (grid[row][col].value != 0) {
                    grid[row][col] = SudokuCell(
                        row, 
                        col, 
                        grid[row][col].value, 
                        true // фиксированная ячейка
                    )
                }
            }
        }
    }
}