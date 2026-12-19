package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ExploreActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_explore)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
        loadCourses()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.nav_home_avrv)
        val navGrowth = findViewById<LinearLayout>(R.id.nav_growth_avrv)
        val navSettings = findViewById<LinearLayout>(R.id.nav_settings_avrv)

        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navGrowth.setOnClickListener {
            startActivity(Intent(this, Growth::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun loadCourses() {
        val container = findViewById<LinearLayout>(R.id.container_courses_avrv)
        container.removeAllViews()

        db.collection("courses").orderBy("order").get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    FirestoreSeeder.seedDatabase { success, msg ->
                        if (success) {
                            loadCourses()
                        } else {
                            showDefaultCourses(container)
                        }
                    }
                } else {
                    for (doc in documents) {
                        val courseId = doc.id
                        val title = doc.getString("title") ?: "Course Title"
                        val desc = doc.getString("description") ?: ""
                        val totalTopics = doc.getLong("totalTopics")?.toInt() ?: 5

                        val cardView = createCourseCard(courseId, title, desc, totalTopics)
                        container.addView(cardView)
                    }
                }
            }
            .addOnFailureListener {
                showDefaultCourses(container)
            }
    }

    private fun showDefaultCourses(container: LinearLayout) {
        val defaultCourses = listOf(
            Triple("course_programming", "Programming Fundamentals", "Variables, control statements, functions, and arrays."),
            Triple("course_db", "Database Management", "SQL queries, relational concepts, joins, and normalization."),
            Triple("course_networks", "Computer Networks & Administration", "OSI model, TCP/IP, IP addressing, routing & subnetting."),
            Triple("course_os", "Operating Systems", "Processes, CPU scheduling, memory management, and file systems."),
            Triple("course_cybersecurity", "Cybersecurity Fundamentals", "Threats, authentication, access control, and encryption.")
        )

        for ((id, title, desc) in defaultCourses) {
            val cardView = createCourseCard(id, title, desc, 5)
            container.addView(cardView)
        }
    }

    private fun createCourseCard(courseId: String, title: String, desc: String, topicsCount: Int): CardView {
        val card = CardView(this).apply {
            radius = 32f
            cardElevation = 2f
            setCardBackgroundColor(getColor(R.color.white))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 24)
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
        }

        val titleTv = TextView(this).apply {
            text = title
            textSize = 17f
            setTextColor(getColor(R.color.text_primary))
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        val descTv = TextView(this).apply {
            text = desc
            textSize = 13f
            setTextColor(getColor(R.color.text_secondary))
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
            setPadding(0, 8, 0, 16)
        }

        val btn = androidx.appcompat.widget.AppCompatButton(this).apply {
            text = "View Course ($topicsCount Topics)"
            textSize = 13f
            setTextColor(getColor(R.color.black))
            background = getDrawable(R.drawable.bg_primary_button_vibrant)
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            isAllCaps = false
            setOnClickListener {
                val intent = Intent(this@ExploreActivity, CourseDetailActivity::class.java).apply {
                    putExtra("COURSE_ID", courseId)
                    putExtra("COURSE_TITLE", title)
                }
                startActivity(intent)
            }
        }

        layout.addView(titleTv)
        layout.addView(descTv)
        layout.addView(btn)
        card.addView(layout)

        return card
    }
}