package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore

class LessonViewerActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var courseId: String = ""
    private var topicId: String = ""
    private var topicTitle: String = ""
    private var lessonId: String = ""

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
        lessonId = intent.getStringExtra("LESSON_ID") ?: ""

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
        val tvDifficulty = findViewById<TextView>(R.id.tv_lesson_difficulty_tag_avrv)
        val tvDuration = findViewById<TextView>(R.id.tv_lesson_duration_avrv)
        val cardMedia = findViewById<CardView>(R.id.card_media_container_avrv)
        val webVideo = findViewById<WebView>(R.id.web_video_player_avrv)

        val docRef = if (lessonId.isNotEmpty()) {
            db.collection("tbl_modules").document(lessonId)
        } else {
            db.collection("topics").document(topicId)
        }

        docRef.get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val title = doc.getString("title") ?: topicTitle
                    findViewById<TextView>(R.id.tv_header_topic_title_avrv).text = title
                    findViewById<TextView>(R.id.tv_lesson_title_avrv).text = title

                    val difficulty = doc.getString("difficulty_level") ?: "Easy"
                    val duration = doc.getLong("estimated_duration")?.toInt() ?: 10
                    tvDifficulty.text = difficulty.uppercase()
                    tvDuration.text = "Estimated $duration minutes read"

                    val objectives = (doc.get("learningObjectives") as? List<*>)?.joinToString("\n• ", "• ")
                    if (!objectives.isNullOrEmpty()) {
                        tvObjectives.text = objectives
                    }

                    val mainText = doc.getString("lessonText")
                    if (!mainText.isNullOrEmpty()) {
                        tvContent.text = mainText
                    }

                    val mediaUrl = doc.getString("media_url")
                    val contentType = doc.getString("content_type")

                    if (!mediaUrl.isNullOrEmpty() && (contentType == "video" || mediaUrl.contains("http"))) {
                        cardMedia.visibility = View.VISIBLE
                        webVideo.settings.javaScriptEnabled = true
                        webVideo.webChromeClient = WebChromeClient()
                        val html = "<html><body style='margin:0;padding:0;'><iframe width='100%' height='100%' src='$mediaUrl' frameborder='0' allowfullscreen></iframe></body></html>"
                        webVideo.loadData(html, "text/html", "utf-8")
                    } else {
                        cardMedia.visibility = View.GONE
                    }
                    return@addOnSuccessListener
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