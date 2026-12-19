package com.example.e_learning_app

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PracticeExerciseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_practice_exercise)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageView>(R.id.btn_close_avrv).setOnClickListener { finish() }

        val btnIf = findViewById<Button>(R.id.btn_opt_if_avrv)
        val btnElse = findViewById<Button>(R.id.btn_opt_else_avrv)
        val btnElif = findViewById<Button>(R.id.btn_opt_elif_avrv)
        val btnCheck = findViewById<Button>(R.id.btn_check_exercise_avrv)

        var selectedOption = ""

        btnIf.setOnClickListener {
            selectedOption = "if"
            Toast.makeText(this, "Selected: if", Toast.LENGTH_SHORT).show()
        }

        btnElse.setOnClickListener {
            selectedOption = "else"
            Toast.makeText(this, "Selected: else", Toast.LENGTH_SHORT).show()
        }

        btnElif.setOnClickListener {
            selectedOption = "elif"
            Toast.makeText(this, "Selected: elif", Toast.LENGTH_SHORT).show()
        }

        btnCheck.setOnClickListener {
            if (selectedOption == "else") {
                Toast.makeText(this, "Correct! Great job! 🎉", Toast.LENGTH_LONG).show()
                finish()
            } else if (selectedOption.isEmpty()) {
                Toast.makeText(this, "Please select an option first", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Incorrect. Try again!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}