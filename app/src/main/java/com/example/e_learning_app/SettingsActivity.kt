package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SettingsActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
        loadUserProfile()
        setupLogout()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.nav_home_avrv)
        val navExplore = findViewById<LinearLayout>(R.id.nav_explore_avrv)
        val navGrowth = findViewById<LinearLayout>(R.id.nav_growth_avrv)

        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navExplore.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navGrowth.setOnClickListener {
            startActivity(Intent(this, Growth::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun loadUserProfile() {
        val tvName = findViewById<TextView>(R.id.tv_profile_name_avrv)
        val tvEmail = findViewById<TextView>(R.id.tv_profile_email_avrv)

        val user = auth.currentUser
        if (user != null) {
            tvEmail.text = user.email ?: "No Email"
            val uid = user.uid

            db.collection("tbl_users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val fullname = doc.getString("fullname_avrv")
                        if (!fullname.isNullOrEmpty()) {
                            tvName.text = fullname
                        }
                    }
                }
        }
    }

    private fun setupLogout() {
        val btnLogout = findViewById<Button>(R.id.btn_logout_avrv)
        btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, login::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}