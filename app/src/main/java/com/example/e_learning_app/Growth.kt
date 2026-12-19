package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Growth : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_growth)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
        loadGrowthData()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.nav_home_avrv)
        val navExplore = findViewById<LinearLayout>(R.id.nav_explore_avrv)
        val navSettings = findViewById<LinearLayout>(R.id.nav_settings_avrv)

        navHome?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navExplore?.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navSettings?.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun loadGrowthData() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("tbl_users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val streak = doc.getLong("currentStreak")?.toInt() ?: 0
                }
            }
    }
}