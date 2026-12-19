package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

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
    }

    private fun setupNavigation() {
        val navExplore = findViewById<LinearLayout>(R.id.nav_explore_avrv)
        val navGrowth = findViewById<LinearLayout>(R.id.nav_growth_avrv)
        val navSettings = findViewById<LinearLayout>(R.id.nav_settings_avrv)

        navExplore?.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
            overridePendingTransition(0, 0)
        }

        navGrowth?.setOnClickListener {
            startActivity(Intent(this, Growth::class.java))
            overridePendingTransition(0, 0)
        }

        navSettings?.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            overridePendingTransition(0, 0)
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
}