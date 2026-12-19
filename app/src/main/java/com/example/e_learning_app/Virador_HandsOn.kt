package com.example.e_learning_app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import android.content.Intent

class Virador_HandsOn : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_virador_handson)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val et_avrv = findViewById<EditText>(R.id.et_avrv)
        val btn_avrv = findViewById<Button>(R.id.btn_avrv)

        val conn = FirebaseFirestore.getInstance()

        btn_avrv.setOnClickListener {
            val post = et_avrv.text.toString()

            conn.collection("tbl_posts").add(
                mapOf(
                    //field to value
                    "contentavrv" to post,
                    "usernameavrv" to "anonymous",
                    "likesavrv" to 67,
                    "commentsavrv" to 67,
                    "createdateavrv" to FieldValue.serverTimestamp()
                )
            ).addOnSuccessListener {
                Toast.makeText(this, "Posted Successfully!", Toast.LENGTH_SHORT).show()
               startActivity(Intent(this, Display::class.java))
               finish()
            }
        }
    }
}