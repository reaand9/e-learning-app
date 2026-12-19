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
import com.google.firebase.firestore.FirebaseFirestore

class LessonViewerActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var courseId: String = ""
    private var topicId: String = ""
    private var topicTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lesson_viewer)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        courseId = intent.getStringExtra("COURSE_ID") ?: ""
        topicId = intent.getStringExtra("TOPIC_ID") ?: ""
        topicTitle = intent.getStringExtra("TOPIC_TITLE") ?: "Topic Lesson"

        findViewById<ImageView>(R.id.btn_back_avrv).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tv_header_topic_title_avrv).text = topicTitle
        findViewById<TextView>(R.id.tv_lesson_title_avrv).text = topicTitle

        loadLessonContent()

        findViewById<Button>(R.id.btn_take_quiz_avrv).setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java).apply {
                putExtra("COURSE_ID", courseId)
                putExtra("TOPIC_ID", topicId)
                putExtra("TOPIC_TITLE", topicTitle)
            }
            startActivity(intent)
        }
    }

    private fun loadLessonContent() {
        val tvObjectives = findViewById<TextView>(R.id.tv_lesson_objectives_avrv)
        val tvContent = findViewById<TextView>(R.id.tv_lesson_content_avrv)

        db.collection("topics").document(topicId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val objectives = (doc.get("learningObjectives") as? List<*>)?.joinToString("\n• ", "• ")
                    if (!objectives.isNullOrEmpty()) {
                        tvObjectives.text = objectives
                    }

                    val mainText = doc.getString("lessonText")
                    if (!mainText.isNullOrEmpty()) {
                        tvContent.text = mainText
                        return@addOnSuccessListener
                    }
                }
                showFallbackLesson(tvObjectives, tvContent)
            }
            .addOnFailureListener {
                showFallbackLesson(tvObjectives, tvContent)
            }
    }

    private fun showFallbackLesson(tvObjectives: TextView, tvContent: TextView) {
        val sampleLesson = buildString {
            append("1. INTRODUCTION & OVERVIEW\n")
            append("Welcome to $topicTitle! In technology and computer science, mastering this concept provides the foundation for building scalable, efficient software systems.\n\n")
            append("2. CORE CONCEPTS & EXPLANATION\n")
            append("When computers execute code, instructions are processed sequentially by the CPU. Memory allocation, data structure organization, and algorithm logic determine how fast and reliable applications perform in production environments.\n\n")
            append("3. PRACTICAL EXAMPLE & CODE / DIAGRAM\n")
            append("For instance, consider managing student data in an e-learning platform:\n")
            append("• Step 1: Input user information (Full name, Email, Contact).\n")
            append("• Step 2: Validate fields for correctness and null safety.\n")
            append("• Step 3: Persist state securely in Cloud Firestore.\n\n")
            append("4. KEY TAKEAWAYS\n")
            append("• Clean code reduces execution latency and bug frequency.\n")
            append("• Always structure database schemas to avoid redundant lookups.\n")
            append("• Verify all logic before proceeding to assessment quizzes.")
        }

        tvContent.text = sampleLesson
    }
}