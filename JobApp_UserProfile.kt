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
        val tabApplications = findViewById<LinearLayout>(R.id.navApplicationsTab_grp8)

        fun updateInitials(name: String) {
            val parts = name.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
            txtInitials.text = when {
                parts.size >= 2 -> "${parts.first().first().uppercaseChar()}${parts.last().first().uppercaseChar()}"
                parts.size == 1 -> parts.first().take(2).uppercase()
                else -> "XX"
            }
        }

        //start connection
        val conn = FirebaseFirestore.getInstance()

        //gets logged in user
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val fallback = user.displayName?.takeIf { it.isNotBlank() } ?: "User"
            txtFullName.text = fallback
            updateInitials(fallback)
            txtEmail.text = user.email?.takeIf { it.isNotBlank() } ?: "email"

            conn.collection("tbl_users").document(user.uid).get()
                .addOnSuccessListener { profile ->
                    val fullname = profile.getString("fullname")?.takeIf { it.isNotBlank() } ?: fallback
                    txtFullName.text = fullname
                    updateInitials(fullname)

                    val email = profile.getString("email")?.takeIf { it.isNotBlank() }
                    if (email != null) {
                        txtEmail.text = email
                    }

                    val resumeLink = profile.getString("resume_link")?.takeIf { it.isNotBlank() }
                    if (resumeLink != null) {
                        txtResumeUrl.text = resumeLink
                    }
                }
        } else {
            txtFullName.text = ""
            txtInitials.text = "XX"
        }

        //redirect to job list page when Jobs is clicked
        tabJobs.setOnClickListener {
            val intent = Intent(this, JobApp_JobLists::class.java)
            startActivity(intent)
            finish()
        }

        //redirect to applications page when Applications is clicked
        tabApplications.setOnClickListener {
            val intent = Intent(this, JobApp_Application::class.java)
            startActivity(intent)
            finish()
        }

        //sign out and redirect to login page when Log out is clicked
        rowLogOut.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, JobApp_Login::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}
