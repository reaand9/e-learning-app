package com.example.e_learning_app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Selection
import android.text.Spannable
import android.text.SpannableString
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.text.style.ForegroundColorSpan
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class signup : AppCompatActivity() {

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBack_avrv = findViewById<ImageView>(R.id.btn_back_avrv)
        val etFullname_avrv = findViewById<EditText>(R.id.et_fullname_avrv)
        val etEmail_avrv = findViewById<EditText>(R.id.et_email_avrv)
        val etContact_avrv = findViewById<EditText>(R.id.et_contact_avrv)
        val etPassword_avrv = findViewById<EditText>(R.id.et_password_avrv)
        val etConfirmPassword_avrv = findViewById<EditText>(R.id.et_confirm_password_avrv)
        val btnTogglePassword_avrv = findViewById<ImageView>(R.id.btn_toggle_password_avrv)
        val btnToggleConfirmPassword_avrv = findViewById<ImageView>(R.id.btn_toggle_confirm_password_avrv)
        val btnCreateAccount_avrv = findViewById<Button>(R.id.btn_create_account_avrv)
        val tvTerms_avrv = findViewById<TextView>(R.id.tv_terms_avrv)
        val tvLoginLink_avrv = findViewById<TextView>(R.id.tv_login_link_avrv)

        // auth connection
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()

        // Back button
        btnBack_avrv.setOnClickListener {
            finish()
        }

        // Toggle Password visibility
        btnTogglePassword_avrv.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword_avrv.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnTogglePassword_avrv.setImageResource(R.drawable.ic_eye_off)
            } else {
                etPassword_avrv.transformationMethod = PasswordTransformationMethod.getInstance()
                btnTogglePassword_avrv.setImageResource(R.drawable.ic_eye)
            }
            Selection.setSelection(etPassword_avrv.text, etPassword_avrv.text.length)
        }

        // Toggle Confirm Password visibility
        btnToggleConfirmPassword_avrv.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                etConfirmPassword_avrv.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnToggleConfirmPassword_avrv.setImageResource(R.drawable.ic_eye_off)
            } else {
                etConfirmPassword_avrv.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggleConfirmPassword_avrv.setImageResource(R.drawable.ic_eye)
            }
            Selection.setSelection(etConfirmPassword_avrv.text, etConfirmPassword_avrv.text.length)
        }

        // Highlight Terms of Use & Privacy Policy
        val fullText = "By continuing you accept our Terms of Use, our Privacy Policy and that your data is stored in the Philippines."
        val spannable = SpannableString(fullText)
        val termsStart = fullText.indexOf("Terms of Use")
        if (termsStart != -1) {
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#3877F6")),
                termsStart,
                termsStart + "Terms of Use".length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        val privacyStart = fullText.indexOf("Privacy Policy")
        if (privacyStart != -1) {
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#3877F6")),
                privacyStart,
                privacyStart + "Privacy Policy".length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        tvTerms_avrv.text = spannable

        // Navigate to Login Activity
        tvLoginLink_avrv.setOnClickListener {
            startActivity(Intent(this, login::class.java))
            finish()
        }

        // Create Account Action
        btnCreateAccount_avrv.setOnClickListener {
            val fullname = etFullname_avrv.text.toString().trim()
            val email = etEmail_avrv.text.toString().trim()
            val contact = etContact_avrv.text.toString().trim()
            val password = etPassword_avrv.text.toString().trim()
            val confirmPassword = etConfirmPassword_avrv.text.toString().trim()

            //validations if the fields are empty
            if (fullname.isEmpty()) {
                etFullname_avrv.error = "Please enter your full name"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                etEmail_avrv.error = "Please enter an email address"
                return@setOnClickListener
            }
            if (contact.isEmpty()) {
                etContact_avrv.error = "Please enter your contact number"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                etPassword_avrv.error = "Please enter a password"
                return@setOnClickListener
            }
            if (confirmPassword.isEmpty()) {
                etConfirmPassword_avrv.error = "Please confirm your password"
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                etConfirmPassword_avrv.error = "Passwords do not match"
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: return@addOnSuccessListener

                    val userMap = mapOf(
                        "fullname_avrv" to fullname,
                        "firstName" to fullname.substringBefore(" "),
                        "contact_avrv" to contact,
                        "email_avrv" to email,
                        "profilePicture" to "default",
                        "role" to "User"
                    )

                    conn.collection("tbl_users").document(uid).set(userMap)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Account Created Successfully!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, login::class.java)
                            startActivity(intent)
                            finish()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Failed to save user data: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Sign up failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}