package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
        setupCourseButtons()
        setupInteractiveCards()
        loadDynamicProgress()
    }

    private fun setupNavigation() {
        val navExplore = findViewById<LinearLayout>(R.id.nav_explore_avrv)
        val navSettings = findViewById<LinearLayout>(R.id.nav_settings_avrv)

        navExplore?.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
            overridePendingTransition(0, 0)
        }

        navSettings?.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            overridePendingTransition(0, 0)
        }
    }

    private fun setupInteractiveCards() {
        // Flashcards card -> Opens Flashcards Bottom Sheet Dialog matching reference UI
        findViewById<CardView>(R.id.card_flashcards_avrv)?.setOnClickListener {
            val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_flashcards_menu, findViewById(android.R.id.content), false)
            val bottomSheetDialog = BottomSheetDialog(this)
            bottomSheetDialog.setContentView(dialogView)

            dialogView.findViewById<CardView>(R.id.card_deck_1_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
                val intent = Intent(this, FlashcardPracticeActivity::class.java).apply {
                    putExtra("DECK_TITLE", "Programming Algorithms")
                }
                startActivity(intent)
            }

            dialogView.findViewById<CardView>(R.id.card_deck_2_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
                val intent = Intent(this, FlashcardPracticeActivity::class.java).apply {
                    putExtra("DECK_TITLE", "Network Protocols & Subnetting")
                }
                startActivity(intent)
            }

            dialogView.findViewById<Button>(R.id.btn_my_activity_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
                startActivity(Intent(this, ExploreActivity::class.java))
            }

            bottomSheetDialog.show()
        }

        // Practice card -> Opens Practice Quizzes on completed/active courses
        findViewById<CardView>(R.id.card_practice_avrv)?.setOnClickListener {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                db.collection("userProgress")
                    .whereEqualTo("uid", uid)
                    .get()
                    .addOnSuccessListener { docs ->
                        var targetCourseId = "course_programming"
                        val targetCourseTitle = "Programming Fundamentals"
                        if (!docs.isEmpty) {
                            for (doc in docs) {
                                val completed = (doc.get("completedTopics") as? List<*>)?.size ?: 0
                                if (completed > 0) {
                                    targetCourseId = doc.getString("courseId") ?: "course_programming"
                                    break
                                }
                            }
                        }
                        val intent = Intent(this, CourseDetailActivity::class.java).apply {
                            putExtra("COURSE_ID", targetCourseId)
                            putExtra("COURSE_TITLE", targetCourseTitle)
                        }
                        startActivity(intent)
                    }
                    .addOnFailureListener {
                        val intent = Intent(this, CourseDetailActivity::class.java).apply {
                            putExtra("COURSE_ID", "course_programming")
                            putExtra("COURSE_TITLE", "Programming Fundamentals")
                        }
                        startActivity(intent)
                    }
            } else {
                val intent = Intent(this, ExploreActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun setupCourseButtons() {
        val courseMapping: Map<Int, Pair<String, String>> = mapOf(
            R.id.button54 to Pair("course_networks", "Network Administration"),
            R.id.button5313 to Pair("course_os", "Operating Systems"),
            R.id.button9876 to Pair("course_os_unix", "Alternative Operating Systems"),
            R.id.buttondrdfgs to Pair("course_cybersecurity", "Ethical Hacking"),
            R.id.buttonsegs42 to Pair("course_programming", "Applications Development")
        )

        for ((btnId, courseData) in courseMapping) {
            findViewById<Button>(btnId)?.setOnClickListener {
                val intent = Intent(this, CourseDetailActivity::class.java).apply {
                    putExtra("COURSE_ID", courseData.first)
                    putExtra("COURSE_TITLE", courseData.second)
                }
                startActivity(intent)
            }
        }
    }

    private fun loadDynamicProgress() {
        val uid = auth.currentUser?.uid ?: return
        val courseMapping = mapOf(
            R.id.button54 to "course_networks",
            R.id.button5313 to "course_os",
            R.id.button9876 to "course_os_unix",
            R.id.buttondrdfgs to "course_cybersecurity",
            R.id.buttonsegs42 to "course_programming"
        )

        for ((btnId, courseId) in courseMapping) {
            db.collection("userProgress").document("${uid}_${courseId}").get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val completed = (doc.get("completedTopics") as? List<*>)?.size ?: 0
                        val percent = (completed * 100) / 5
                        val btn = findViewById<Button>(btnId)
                        if (btn != null && percent > 0) {
                            btn.text = "Continue Learning ($percent% Complete)"
                        }
                    }
                }
        }
    }
}