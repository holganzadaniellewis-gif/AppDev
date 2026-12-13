package com.example.holganza_handson

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class JobApp_UserProfile : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_user_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //views variables
        val txtInitials = findViewById<TextView>(R.id.profileInitialsText_grp8)
        val txtFullName = findViewById<TextView>(R.id.profileNameText_grp8)
        val txtEmail = findViewById<TextView>(R.id.profileEmailText_grp8)
        val txtResumeUrl = findViewById<TextView>(R.id.resumeUrlText_grp8)
        val rowLogOut = findViewById<LinearLayout>(R.id.logOutRow_grp8)
        val tabJobs = findViewById<LinearLayout>(R.id.navJobsTab_grp8)

        //start auth and firestore
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()
        val currentUser = auth.currentUser

        //load signed-in user details if available
        if (currentUser != null) {
            txtEmail.text = currentUser.email ?: "email"
            conn.collection("tbl_users").document(currentUser.uid).get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val fullname = doc.getString("fullname").orEmpty()
                        val email = doc.getString("email").orEmpty()
                        val resumeLink = doc.getString("resume_link").orEmpty()

                        if (fullname.isNotEmpty()) {
                            txtFullName.text = fullname
                            val parts = fullname.trim().split("\\s+".toRegex())
                            val initials = when {
                                parts.size >= 2 -> "${parts.first().first().uppercaseChar()}${parts.last().first().uppercaseChar()}"
                                parts.size == 1 && parts.first().isNotEmpty() -> parts.first().take(2).uppercase()
                                else -> "XX"
                            }
                            txtInitials.text = initials
                        }
                        if (email.isNotEmpty()) {
                            txtEmail.text = email
                        }
                        if (resumeLink.isNotEmpty()) {
                            txtResumeUrl.text = resumeLink
                        }
                    }
                }
        }

        //redirect to job list page when Jobs is clicked
        tabJobs.setOnClickListener {
            val intent = Intent(this, JobApp_JobLists::class.java)
            startActivity(intent)
        }

        //sign out and redirect to login page when Log out is clicked
        rowLogOut.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, JobApp_Login::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}
