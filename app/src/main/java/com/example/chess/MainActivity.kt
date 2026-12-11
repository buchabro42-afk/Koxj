package com.example.chess

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var chessView: ChessView
    private lateinit var statusText: TextView
    private lateinit var btnNewGame: Button
    private lateinit var btnDifficulty: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        chessView = findViewById(R.id.chessView)
        statusText = findViewById(R.id.statusText)
        btnNewGame = findViewById(R.id.btnNewGame)
        btnDifficulty = findViewById(R.id.btnDifficulty)

        btnNewGame.setOnClickListener {
            chessView.newGame()
            updateStatus("Ваш ход (белые)")
        }

        btnDifficulty.setOnClickListener {
            chessView.cycleDifficulty()
            updateDifficultyButton()
        }

        chessView.onMoveMade = { status ->
            updateStatus(status)
        }

        updateDifficultyButton()
    }

    private fun updateStatus(text: String) {
        statusText.text = text
    }

    private fun updateDifficultyButton() {
        btnDifficulty.text = "Сложность: ${chessView.getDifficultyName()}"
    }
}
