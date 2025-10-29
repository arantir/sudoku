package com.example.mysudokuapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_start)
        
        setupButtons()
    }
    
    private fun setupButtons() {
        val startGameButton = findViewById<Button>(R.id.startGameButton)
        val exitButton = findViewById<Button>(R.id.exitButton)
        
        startGameButton.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            startActivity(intent)
        }
        
        exitButton.setOnClickListener {
            finish()
        }
    }
}