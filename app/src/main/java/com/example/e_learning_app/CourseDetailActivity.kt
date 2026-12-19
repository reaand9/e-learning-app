package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var courseId: String = ""
    private var courseTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_course_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        courseId = intent.getStringExtra("COURSE_ID") ?: "course_programming"
        courseTitle = intent.getStringExtra("COURSE_TITLE") ?: "Course Details"

        findViewById<ImageView>(R.id.btn_back_avrv).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tv_header_title_avrv).text = courseTitle
        findViewById<TextView>(R.id.tv_course_title_avrv).text = courseTitle

        loadCourseAndTopics()
    }

    private fun loadCourseAndTopics() {
        val container = findViewById<LinearLayout>(R.id.container_topics_avrv)
        container.removeAllViews()

        db.collection("courses").document(courseId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val desc = doc.getString("description")
                    if (!desc.isNullOrEmpty()) {
                        findViewById<TextView>(R.id.tv_course_desc_avrv).text = desc
                    }
                }
            }

        val uid = auth.currentUser?.uid ?: ""
        val progressDocRef = if (uid.isNotEmpty()) db.collection("userProgress").document("${uid}_${courseId}") else null

        progressDocRef?.get()?.addOnSuccessListener { pDoc ->
            val completedTopics = (pDoc.get("completedTopics") as? List<*>)?.mapNotNull { it.toString() } ?: emptyList()
            fetchTopics(completedTopics)
        }?.addOnFailureListener {
            fetchTopics(emptyList())
        } ?: fetchTopics(emptyList())
    }

    private fun fetchTopics(completedTopicIds: List<String>) {
        val container = findViewById<LinearLayout>(R.id.container_topics_avrv)

        db.collection("topics")
            .whereEqualTo("courseId", courseId)
            .orderBy("order")
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    showDefaultTopics(container, completedTopicIds)
                } else {
                    val total = documents.size()
                    val completedCount = completedTopicIds.size
                    val percent = if (total > 0) (completedCount * 100) / total else 0

                    updateProgressUI(percent, total)

                    var previousCompleted = true
                    for ((index, doc) in documents.withIndex()) {
                        val topicId = doc.id
                        val title = doc.getString("title") ?: "Topic ${index + 1}"
                        val isCompleted = completedTopicIds.contains(topicId)
                        val isUnlocked = index == 0 || previousCompleted

                        val card = createTopicCard(topicId, title, index + 1, isUnlocked, isCompleted)
                        container.addView(card)

                        previousCompleted = isCompleted
                    }
                }
            }
            .addOnFailureListener {
                showDefaultTopics(container, completedTopicIds)
            }
    }

    private fun updateProgressUI(percent: Int, total: Int) {
        findViewById<TextView>(R.id.tv_course_progress_percentage_avrv).text = "$percent% Complete"
        findViewById<ProgressBar>(R.id.progress_course_avrv).progress = percent
        findViewById<TextView>(R.id.tv_course_topics_count_avrv).text = "$total Topics • $total Quizzes"
    }

    private fun showDefaultTopics(container: LinearLayout, completedTopicIds: List<String>) {
        val topicList = when (courseId) {
            "course_db" -> listOf(
                "Introduction to Database Management",
                "Relational Database Concepts",
                "SQL Fundamentals",
                "Database Relationships & Joins",
                "Database Normalization"
            )
            "course_networks" -> listOf(
                "Introduction to Computer Networks",
                "OSI and TCP/IP Models",
                "IP Addressing and Subnetting",
                "Routing and Switching",
                "Network Security Fundamentals"
            )
            "course_os" -> listOf(
                "Introduction to Operating Systems",
                "Process Management and Threads",
                "CPU Scheduling Algorithms",
                "Memory Management & Virtual Memory",
                "Deadlocks and File Systems"
            )
            "course_cybersecurity" -> listOf(
                "Introduction to Cybersecurity",
                "Common Cyber Threats & Vulnerabilities",
                "Authentication and Access Control",
                "Encryption Fundamentals",
                "Network and Information Security"
            )
            else -> listOf(
                "Introduction to Programming",
                "Variables, Data Types, and Operators",
                "Conditional Statements and Loops",
                "Functions and Methods",
                "Arrays and Basic Problem Solving"
            )
        }

        val total = topicList.size
        val completedCount = completedTopicIds.size
        val percent = if (total > 0) (completedCount * 100) / total else 0
        updateProgressUI(percent, total)

        var previousCompleted = true
        for ((index, topicTitle) in topicList.withIndex()) {
            val topicId = "${courseId}_topic_${index + 1}"
            val isCompleted = completedTopicIds.contains(topicId)
            val isUnlocked = index == 0 || previousCompleted

            val card = createTopicCard(topicId, topicTitle, index + 1, isUnlocked, isCompleted)
            container.addView(card)

            previousCompleted = isCompleted
        }
    }

    private fun createTopicCard(
        topicId: String,
        title: String,
        topicNumber: Int,
        isUnlocked: Boolean,
        isCompleted: Boolean
    ): CardView {
        val card = CardView(this).apply {
            radius = 28f
            cardElevation = 2f
            setCardBackgroundColor(getColor(R.color.white))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 20)
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 32, 32, 32)
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val textLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val numberTv = TextView(this).apply {
            text = "TOPIC $topicNumber"
            textSize = 11f
            setTextColor(getColor(if (isCompleted) R.color.primary_green_dark else R.color.text_secondary))
            typeface = ResourcesCompat.getFont(this@CourseDetailActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        val titleTv = TextView(this).apply {
            text = title
            textSize = 15f
            setTextColor(getColor(if (isUnlocked) R.color.text_primary else R.color.input_hint))
            typeface = ResourcesCompat.getFont(this@CourseDetailActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        textLayout.addView(numberTv)
        textLayout.addView(titleTv)
        layout.addView(textLayout)

        val statusTv = TextView(this).apply {
            text = when {
                isCompleted -> "Completed ✓"
                isUnlocked -> "Start ➔"
                else -> "Locked 🔒"
            }
            textSize = 13f
            setTextColor(getColor(when {
                isCompleted -> R.color.primary_green
                isUnlocked -> R.color.link_blue
                else -> R.color.input_hint
            }))
            typeface = ResourcesCompat.getFont(this@CourseDetailActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        layout.addView(statusTv)

        card.addView(layout)

        if (isUnlocked) {
            card.setOnClickListener {
                val intent = Intent(this, LessonViewerActivity::class.java).apply {
                    putExtra("COURSE_ID", courseId)
                    putExtra("TOPIC_ID", topicId)
                    putExtra("TOPIC_TITLE", title)
                }
                startActivity(intent)
            }
        } else {
            card.alpha = 0.6f
        }

        return card
    }
}