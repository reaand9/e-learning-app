package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PracticeWorkoutActivity : AppCompatActivity() {

    private var topicTitle: String = "Logic, Control Flow and Filtering"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_practice_workout)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        topicTitle = intent.getStringExtra("TOPIC_TITLE") ?: "Logic, Control Flow and Filtering"
        findViewById<TextView>(R.id.tv_workout_topic_title_avrv).text = topicTitle

        findViewById<ImageView>(R.id.btn_back_avrv).setOnClickListener { finish() }

        findViewById<Button>(R.id.btn_start_workout_avrv).setOnClickListener {
            val intent = Intent(this, PracticeExerciseActivity::class.java).apply {
                putExtra("TOPIC_TITLE", topicTitle)
            }
            startActivity(intent)
        }
    }
}