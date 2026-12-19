package com.example.e_learning_app

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import android.view.LayoutInflater
import android.text.format.DateFormat
import android.content.Intent

class Display : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_display)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val linear_avrv = findViewById<LinearLayout>(R.id.linear_avrv)
        val btnCreatePost = findViewById<LinearLayout>(R.id.btnCreatePost)

        val conn = FirebaseFirestore.getInstance()

        btnCreatePost.setOnClickListener {
           val intent = Intent(this, Virador_HandsOn::class.java)
           startActivity(intent)
        }

        conn.collection("tbl_posts").addSnapshotListener { documents, exception ->

            if(documents != null) {
                for (document in documents) {
                    val inflater = LayoutInflater.from(this)
//                    //template .inflate("from what xml", "to what view", false)
                    val template = inflater.inflate(R.layout.activity_post_template, linear_avrv, false)

                    val txtcontent = template.findViewById<TextView>(R.id.tv_avrv)
                    val txtusername = template.findViewById<TextView>(R.id.userName_avrv)
                    val txtlikes = template.findViewById<TextView>(R.id.likes_avrv)
                    val txtcomments = template.findViewById<TextView>(R.id.comments_avrv)
                    val txtdate = template.findViewById<TextView>(R.id.date_avrv)

                    txtcontent.text = document.getString("contentavrv")
                    txtusername.text = document.getString("usernameavrv")
                    txtlikes.text = document.getLong("likesavrv").toString()
                    txtcomments.text = document.getLong("commentsavrv").toString()

                    val datetimestamp = document.getTimestamp("createdateavrv")
                    val convertdate = datetimestamp?.toDate()

                    if (convertdate != null) {
                        txtdate.text = DateFormat.format("MMM dd \n hh:mm:ss", convertdate)
                    }

                    linear_avrv.addView(template)
                }
            }
        }
    }
}