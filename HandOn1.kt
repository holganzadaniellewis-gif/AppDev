package com.example.holganza_handson

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import android.content.Intent

class HandOn1 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_hand_on1)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val edtPost = findViewById<EditText>(R.id.edtPost_dlh)
        val btnPost = findViewById<Button>(R.id.btnPost_dlh)

        //start firebase connection
        val  conn = FirebaseFirestore.getInstance()

        btnPost.setOnClickListener {
            //user input
            val post = edtPost.text.toString()

            conn.collection("tbl_posts").add(
                mapOf(
                    //field to value
                    "contentdlh" to post,
                    "useriddlh" to "userid1",
                    "nooflikesdlh" to 0,
                    "noofcommentsdlh" to 0,
                    "createdatedlh" to FieldValue.serverTimestamp()
                )
            ).addOnSuccessListener {
                Toast.makeText(this, "Post Created", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
