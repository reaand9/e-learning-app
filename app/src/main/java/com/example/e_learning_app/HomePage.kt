package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomePage : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home_page)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
        loadLiveUserData()
        loadHorizontalCourses()
        setupInteractiveCards()
        setupAchievementsDialogLauncher()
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

    private fun loadLiveUserData() {
        val user = auth.currentUser
        if (user != null) {
            val uid = user.uid
            db.collection("tbl_users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val name = doc.getString("firstName") ?: doc.getString("fullname_avrv")?.substringBefore(" ") ?: "Student"
                        val streak = doc.getLong("currentStreak")?.toInt() ?: 1

                        findViewById<TextView>(R.id.tv_user_greeting_avrv)?.text = "Welcome back, $name!"
                        findViewById<TextView>(R.id.tv_streak_days_avrv)?.text = "$streak Day Streak"
                    }
                }
        }
    }

    private fun setupAchievementsDialogLauncher() {
        val topStatsLayout = findViewById<LinearLayout>(R.id.avrv_linear_parent)
        topStatsLayout?.setOnClickListener {
            showAchievementsDialog()
        }
    }

    private fun showAchievementsDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_achievements, findViewById(android.R.id.content), false)
        val bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(dialogView)

        dialogView.findViewById<Button>(R.id.btn_close_achievements)?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    private fun loadHorizontalCourses() {
        val container = findViewById<LinearLayout>(R.id.container_horizontal_courses_avrv)
        container?.removeAllViews()

        val courses = listOf(
            Triple("course_networks", "Network Administration", R.drawable.networkadministration),
            Triple("course_os", "Operating Systems", R.drawable.operatingsystems),
            Triple("course_db", "Database Management", R.drawable.database),
            Triple("course_cybersecurity", "Ethical Hacking", R.drawable.ethicalhacking),
            Triple("course_programming", "Applications Development", R.drawable.applicationdevelopment)
        )

        for ((courseId, title, iconRes) in courses) {
            val card = CardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(280.dpToPx(), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, 18, 0)
                }
                radius = 24f
                cardElevation = 2f
                setCardBackgroundColor(getColor(R.color.white))
            }

            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                setPadding(20, 20, 20, 20)
                gravity = android.view.Gravity.CENTER_HORIZONTAL
            }

            val titleTv = TextView(this).apply {
                text = title
                textSize = 17f
                setTextColor(getColor(R.color.text_primary))
                typeface = ResourcesCompat.getFont(this@HomePage, R.font.poppins_regular)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = android.view.Gravity.CENTER
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            }

            val subtitleTv = TextView(this).apply {
                text = "Interactive Technology Course"
                textSize = 12f
                setTextColor(getColor(R.color.text_secondary))
                typeface = ResourcesCompat.getFont(this@HomePage, R.font.poppins_regular)
                gravity = android.view.Gravity.CENTER
                setPadding(0, 2, 0, 10)
            }

            // Image Card Container for Rounded Image Corners
            val imageCard = CardView(this).apply {
                radius = 16f
                cardElevation = 0f
                setCardBackgroundColor(getColor(R.color.white))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 150.dpToPx()).apply {
                    setMargins(0, 4, 0, 14)
                }
            }

            val iv = ImageView(this).apply {
                setImageResource(iconRes)
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            }
            imageCard.addView(iv)

            val btn = androidx.appcompat.widget.AppCompatButton(this).apply {
                text = "Continue Learning"
                textSize = 14f
                setTextColor(getColor(R.color.black))
                background = androidx.core.content.ContextCompat.getDrawable(this@HomePage, R.drawable.bg_primary_button_vibrant)
                typeface = ResourcesCompat.getFont(this@HomePage, R.font.poppins_regular)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                isAllCaps = false
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 48.dpToPx())
                setOnClickListener {
                    val intent = Intent(this@HomePage, CourseDetailActivity::class.java).apply {
                        putExtra("COURSE_ID", courseId)
                        putExtra("COURSE_TITLE", title)
                    }
                    startActivity(intent)
                }
            }

            layout.addView(titleTv)
            layout.addView(subtitleTv)
            layout.addView(imageCard)
            layout.addView(btn)
            card.addView(layout)
            container?.addView(card)
        }
    }

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()

    private fun setupInteractiveCards() {
        // Flashcards card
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

        // Practice card
        findViewById<CardView>(R.id.card_practice_avrv)?.setOnClickListener {
            val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_practice_menu, findViewById(android.R.id.content), false)
            val bottomSheetDialog = BottomSheetDialog(this)
            bottomSheetDialog.setContentView(dialogView)

            dialogView.findViewById<CardView>(R.id.card_practice_topic_1_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
                val intent = Intent(this, PracticeWorkoutActivity::class.java).apply {
                    putExtra("TOPIC_TITLE", "Logic, Control Flow and Filtering")
                }
                startActivity(intent)
            }

            dialogView.findViewById<CardView>(R.id.card_practice_topic_2_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
                val intent = Intent(this, PracticeWorkoutActivity::class.java).apply {
                    putExtra("TOPIC_TITLE", "Introduction to Programming")
                }
                startActivity(intent)
            }

            dialogView.findViewById<Button>(R.id.btn_practice_activity_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
                startActivity(Intent(this, ExploreActivity::class.java))
            }

            dialogView.findViewById<Button>(R.id.btn_all_practice_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
                val intent = Intent(this, CourseDetailActivity::class.java).apply {
                    putExtra("COURSE_ID", "course_programming")
                    putExtra("COURSE_TITLE", "Programming Fundamentals")
                }
                startActivity(intent)
            }

            bottomSheetDialog.show()
        }

        // Featured Track Explore Button
        findViewById<Button>(R.id.btn_explore_track_avrv)?.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
        }
    }
}