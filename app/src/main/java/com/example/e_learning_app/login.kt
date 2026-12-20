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
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class login : AppCompatActivity() {

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBack_avrv = findViewById<ImageView>(R.id.btn_back_avrv)
        val etEmail_avrv = findViewById<EditText>(R.id.et_email_avrv)
        val etPassword_avrv = findViewById<EditText>(R.id.et_password_avrv)
        val btnTogglePassword_avrv = findViewById<ImageView>(R.id.btn_toggle_password_avrv)
        val btnNext_avrv = findViewById<Button>(R.id.btn_next_avrv)
        val tvTerms_avrv = findViewById<TextView>(R.id.tv_terms_avrv)
        val tvSignupLink_avrv = findViewById<TextView>(R.id.tv_signup_link_avrv)

        // firebase connection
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
            // Keep cursor at end of text
            Selection.setSelection(etPassword_avrv.text, etPassword_avrv.text.length)
        }

        // Highlight Terms of Use & Privacy Policy
        val fullText = "By continuing you accept our Terms of Use, our Privacy Policy and that your data is stored in the USA."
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

        // Navigate to Sign Up Activity
        tvSignupLink_avrv.setOnClickListener {
            startActivity(Intent(this, signup::class.java))
            finish()
        }

        // login button
        btnNext_avrv.setOnClickListener {
            val email = etEmail_avrv.text.toString().trim()
            val password = etPassword_avrv.text.toString().trim()

            if (email.isEmpty()) {
                etEmail_avrv.error = "Please enter an email address"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                etPassword_avrv.error = "Please enter a password"
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    Toast.makeText(this, "Logged In Successfully!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, HomePage::class.java)
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Login Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }


        }
    }
}