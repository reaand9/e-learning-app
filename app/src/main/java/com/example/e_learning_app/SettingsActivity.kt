package com.example.e_learning_app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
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
        setupProfileCustomization()
        setupSupportAndAccountActions()
        setupLogout()
    }

    private fun setupNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.nav_home_avrv)
        val navExplore = findViewById<LinearLayout>(R.id.nav_explore_avrv)

        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        navExplore.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
            overridePendingTransition(0, 0)
        }
    }

    private fun loadUserProfile() {
        val tvName = findViewById<TextView>(R.id.tv_profile_name_avrv)
        val tvHandle = findViewById<TextView>(R.id.tv_profile_handle_avrv)

        val user = auth.currentUser
        if (user != null) {
            val email = user.email ?: "student@email.com"
            val handle = "@${email.substringBefore("@")}"
            tvHandle.text = handle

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

    private fun setupProfileCustomization() {
        val cardProfile = findViewById<LinearLayout>(R.id.card_profile_avrv)
        val btnShare = findViewById<Button>(R.id.btn_share_avrv)

        btnShare.setOnClickListener {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Check out my progress on E-Learning App!")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }

        cardProfile.setOnClickListener {
            val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_photo_picker, findViewById(android.R.id.content), false)
            val bottomSheetDialog = BottomSheetDialog(this)
            bottomSheetDialog.setContentView(dialogView)

            dialogView.findViewById<Button>(R.id.btn_take_photo_avrv)?.apply {
                text = "Edit Profile Name"
                setOnClickListener {
                    bottomSheetDialog.dismiss()
                    showEditNameDialog()
                }
            }

            dialogView.findViewById<Button>(R.id.btn_choose_photo_avrv)?.setOnClickListener {
                Toast.makeText(this@SettingsActivity, "Choose a photo action selected", Toast.LENGTH_SHORT).show()
                bottomSheetDialog.dismiss()
            }

            dialogView.findViewById<Button>(R.id.btn_cancel_photo_avrv)?.setOnClickListener {
                bottomSheetDialog.dismiss()
            }

            bottomSheetDialog.show()
        }
    }

    private fun showEditNameDialog() {
        val user = auth.currentUser ?: return
        val uid = user.uid

        val input = EditText(this).apply {
            hint = "Enter your full name"
            setPadding(40, 30, 40, 30)
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Profile Name")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    db.collection("tbl_users").document(uid)
                        .update(
                            mapOf(
                                "fullname_avrv" to newName,
                                "firstName" to newName.substringBefore(" ")
                            )
                        )
                        .addOnSuccessListener {
                            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                            loadUserProfile()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupSupportAndAccountActions() {
        findViewById<LinearLayout>(R.id.btn_get_support_avrv)?.setOnClickListener {
            Toast.makeText(this, "Support: support@e-learning-app.com", Toast.LENGTH_LONG).show()
        }

        findViewById<LinearLayout>(R.id.btn_send_feedback_avrv)?.setOnClickListener {
            Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.btn_setting_terms_avrv)?.setOnClickListener {
            Toast.makeText(this, "Terms of Use: Standard E-Learning terms apply.", Toast.LENGTH_LONG).show()
        }

        findViewById<LinearLayout>(R.id.btn_setting_privacy_avrv)?.setOnClickListener {
            Toast.makeText(this, "Privacy Policy: Your data is secure.", Toast.LENGTH_LONG).show()
        }

        findViewById<LinearLayout>(R.id.btn_change_password_avrv)?.setOnClickListener {
            val email = auth.currentUser?.email
            if (email != null) {
                auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Password reset email sent to $email", Toast.LENGTH_LONG).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to send reset email: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        findViewById<LinearLayout>(R.id.btn_delete_account_avrv)?.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    val user = auth.currentUser
                    user?.delete()?.addOnSuccessListener {
                        Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, login::class.java))
                        finish()
                    }?.addOnFailureListener { e ->
                        Toast.makeText(this, "Deletion failed: ${e.message}. Please re-login.", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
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