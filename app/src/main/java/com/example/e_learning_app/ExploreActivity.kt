package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class ModuleItem(
    val lessonId: String,
    val title: String,
    val desc: String,
    val category: String,
    val difficulty: String,
    val duration: Int,
    val courseId: String,
    val courseTitle: String
)

class ExploreActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val allModules = mutableListOf<ModuleItem>()
    private var selectedCategory: String? = null
    private var searchQuery: String = ""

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
        setupSearchAndCategories()
        loadModulesData()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.nav_home_avrv)
        val navSettings = findViewById<LinearLayout>(R.id.nav_settings_avrv)

        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun setupSearchAndCategories() {
        val etSearch = findViewById<EditText>(R.id.et_search_avrv)
        etSearch?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                filterAndRenderModules()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<CardView>(R.id.card_cat_programming_avrv)?.setOnClickListener {
            toggleCategory("Software Engineering")
        }

        findViewById<CardView>(R.id.card_cat_db_avrv)?.setOnClickListener {
            toggleCategory("Data Engineering")
        }

        findViewById<CardView>(R.id.card_cat_net_avrv)?.setOnClickListener {
            toggleCategory("Infrastructure")
        }

        findViewById<CardView>(R.id.card_cat_sec_avrv)?.setOnClickListener {
            toggleCategory("Security")
        }
    }

    private fun toggleCategory(cat: String) {
        selectedCategory = if (selectedCategory == cat) null else cat
        filterAndRenderModules()
    }

    private fun loadModulesData() {
        db.collection("tbl_modules").get()
            .addOnSuccessListener { docs ->
                if (docs.isEmpty) {
                    FirestoreSeeder.seedDatabase { success, _ ->
                        if (success) {
                            loadModulesData()
                        } else {
                            loadFallbackCourses()
                        }
                    }
                } else {
                    allModules.clear()
                    for (doc in docs) {
                        val m = ModuleItem(
                            lessonId = doc.getString("lesson_id") ?: doc.id,
                            title = doc.getString("title") ?: "Module Title",
                            desc = doc.getString("description") ?: "",
                            category = doc.getString("category") ?: "Software Engineering",
                            difficulty = doc.getString("difficulty_level") ?: "Beginner",
                            duration = doc.getLong("estimated_duration")?.toInt() ?: 10,
                            courseId = doc.getString("courseId") ?: "course_programming",
                            courseTitle = doc.getString("courseTitle") ?: "Course"
                        )
                        allModules.add(m)
                    }
                    filterAndRenderModules()
                }
            }
            .addOnFailureListener {
                loadFallbackCourses()
            }
    }

    private fun filterAndRenderModules() {
        val container = findViewById<LinearLayout>(R.id.container_courses_avrv)
        val tvHeader = findViewById<TextView>(R.id.tv_results_count_avrv)
        container.removeAllViews()

        val filtered = allModules.filter { m ->
            val matchesCategory = selectedCategory == null || m.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isEmpty() ||
                    m.title.contains(searchQuery, ignoreCase = true) ||
                    m.desc.contains(searchQuery, ignoreCase = true) ||
                    m.category.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        tvHeader.text = if (filtered.isEmpty()) "No matching modules found" else "Showing ${filtered.size} Modules"

        for (m in filtered) {
            val card = createModuleCard(m)
            container.addView(card)
        }
    }

    private fun createModuleCard(m: ModuleItem): CardView {
        val card = CardView(this).apply {
            radius = 24f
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
            orientation = LinearLayout.VERTICAL
            setPadding(32, 28, 32, 28)
        }

        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val catTv = TextView(this).apply {
            text = m.category.uppercase()
            textSize = 10f
            setTextColor(getColor(R.color.primary_green_dark))
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val metaTv = TextView(this).apply {
            text = "${m.difficulty} • ${m.duration} min"
            textSize = 11f
            setTextColor(getColor(R.color.text_secondary))
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
        }

        headerLayout.addView(catTv)
        headerLayout.addView(metaTv)

        val titleTv = TextView(this).apply {
            text = m.title
            textSize = 15f
            setTextColor(getColor(R.color.text_primary))
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 6, 0, 4)
        }

        val descTv = TextView(this).apply {
            text = m.desc
            textSize = 12f
            setTextColor(getColor(R.color.text_secondary))
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        val btn = androidx.appcompat.widget.AppCompatButton(this).apply {
            text = "Start Module"
            textSize = 12f
            setTextColor(getColor(R.color.black))
            background = getDrawable(R.drawable.bg_primary_button_vibrant)
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 40.dpToPx()).apply {
                setMargins(0, 12, 0, 0)
            }
            setOnClickListener {
                val intent = Intent(this@ExploreActivity, LessonViewerActivity::class.java).apply {
                    putExtra("COURSE_ID", m.courseId)
                    putExtra("TOPIC_ID", "${m.courseId}_topic_1")
                    putExtra("TOPIC_TITLE", m.title)
                    putExtra("LESSON_ID", m.lessonId)
                }
                startActivity(intent)
            }
        }

        layout.addView(headerLayout)
        layout.addView(titleTv)
        layout.addView(descTv)
        layout.addView(btn)
        card.addView(layout)

        return card
    }

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()

    private fun loadFallbackCourses() {
        val container = findViewById<LinearLayout>(R.id.container_courses_avrv)
        container.removeAllViews()

        val defaultCourses = listOf(
            Triple("course_programming", "Programming Fundamentals", "Variables, control statements, functions, and arrays."),
            Triple("course_db", "Database Management", "SQL queries, relational concepts, joins, and normalization."),
            Triple("course_networks", "Computer Networks & Administration", "OSI model, TCP/IP, IP addressing, routing & subnetting."),
            Triple("course_os", "Operating Systems", "Processes, CPU scheduling, memory management, and file systems."),
            Triple("course_cybersecurity", "Cybersecurity Fundamentals", "Threats, authentication, access control, and encryption.")
        )

        for ((id, title, desc) in defaultCourses) {
            val card = CardView(this).apply {
                radius = 24f
                cardElevation = 2f
                setCardBackgroundColor(getColor(R.color.white))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 20) }
            }

            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(32, 28, 32, 28)
            }

            val titleTv = TextView(this).apply {
                text = title
                textSize = 16f
                setTextColor(getColor(R.color.text_primary))
                typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            }

            val descTv = TextView(this).apply {
                text = desc
                textSize = 12f
                setTextColor(getColor(R.color.text_secondary))
                typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
                setPadding(0, 6, 0, 12)
            }

            val btn = androidx.appcompat.widget.AppCompatButton(this).apply {
                text = "View Course"
                textSize = 12f
                setTextColor(getColor(R.color.black))
                background = getDrawable(R.drawable.bg_primary_button_vibrant)
                typeface = androidx.core.content.res.ResourcesCompat.getFont(this@ExploreActivity, R.font.poppins_regular)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                isAllCaps = false
                setOnClickListener {
                    val intent = Intent(this@ExploreActivity, CourseDetailActivity::class.java).apply {
                        putExtra("COURSE_ID", id)
                        putExtra("COURSE_TITLE", title)
                    }
                    startActivity(intent)
                }
            }

            layout.addView(titleTv)
            layout.addView(descTv)
            layout.addView(btn)
            card.addView(layout)
            container.addView(card)
        }
    }
}