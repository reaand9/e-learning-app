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

class QuizResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_quiz_result)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val score = intent.getIntExtra("SCORE", 0)
        val total = intent.getIntExtra("TOTAL", 5)
        val percent = intent.getIntExtra("PERCENT", 0)
        val passed = intent.getBooleanExtra("PASSED", false)
        val courseId = intent.getStringExtra("COURSE_ID") ?: ""
        val topicTitle = intent.getStringExtra("TOPIC_TITLE") ?: ""

        val tvStatus = findViewById<TextView>(R.id.tv_result_status_avrv)
        val tvSubtitle = findViewById<TextView>(R.id.tv_result_subtitle_avrv)
        val tvPercent = findViewById<TextView>(R.id.tv_score_percentage_avrv)
        val tvFraction = findViewById<TextView>(R.id.tv_score_fraction_avrv)
        val btnAction = findViewById<Button>(R.id.btn_next_action_avrv)
        val imgBadge = findViewById<ImageView>(R.id.img_result_badge_avrv)

        tvPercent.text = "$percent%"
        tvFraction.text = "$score / $total Questions Correct"

        if (passed) {
            tvStatus.text = "Quiz Passed! 🎉"
            tvStatus.setTextColor(getColor(R.color.primary_green_dark))
            tvSubtitle.text = "Great job mastering $topicTitle!"
            btnAction.text = "Continue Learning ➔"
            imgBadge.setImageResource(R.drawable.circlestar)
        } else {
            tvStatus.text = "Keep Practicing! 💪"
            tvStatus.setTextColor(getColor(R.color.text_primary))
            tvSubtitle.text = "You need 70% to pass this quiz. Review the lesson and try again!"
            btnAction.text = "Review & Retake Quiz"
            imgBadge.setImageResource(R.drawable.circle)
        }

        btnAction.setOnClickListener {
            val intent = Intent(this, CourseDetailActivity::class.java).apply {
                putExtra("COURSE_ID", courseId)
                putExtra("COURSE_TITLE", topicTitle)
            }
            startActivity(intent)
            finish()
        }
    }
}