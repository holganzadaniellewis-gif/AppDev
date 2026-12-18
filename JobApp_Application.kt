package com.example.holganza_handson

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class JobApp_Application : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_application)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //views variables
        val applicationsContainer = findViewById<LinearLayout>(R.id.applicationsContainer_grp8)
        val txtPendingCount = findViewById<TextView>(R.id.pendingCountText_grp8)
        val txtAcceptedCount = findViewById<TextView>(R.id.acceptedCountText_grp8)
        val txtRejectedCount = findViewById<TextView>(R.id.rejectedCountText_grp8)

        //bottom navigation tabs
        val tabJobs = findViewById<LinearLayout>(R.id.navJobsTab_grp8)
        val tabApplications = findViewById<LinearLayout>(R.id.navApplicationsTab_grp8)
        val tabProfile = findViewById<LinearLayout>(R.id.navProfileTab_grp8)

        //color pairs for initials badge
        val badgePalettes = listOf(
            Pair("#DCEAF2", "#2E6F95"),
            Pair("#E3EFE5", "#2F6B3A"),
            Pair("#F7E8D0", "#6B4226"),
            Pair("#EFE3F5", "#5E3577"),
            Pair("#F9E1E1", "#8C3232")
        )

        //start authentication and firestore connections
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()
        val user = auth.currentUser

        //redirect to jobs page
        tabJobs.setOnClickListener {
            val intent = Intent(this, JobApp_JobLists::class.java)
            startActivity(intent)
            finish()
        }

        //already on applications page
        tabApplications.setOnClickListener { }

        //redirect to profile page
        tabProfile.setOnClickListener {
            val intent = Intent(this, JobApp_UserProfile::class.java)
            startActivity(intent)
            finish()
        }

        if (user == null) {
            txtPendingCount.text = "0"
            txtAcceptedCount.text = "0"
            txtRejectedCount.text = "0"
            return
        }

        val cardSpacingPx = (12 * resources.displayMetrics.density).toInt()

        //query user's applications (sorted newest first in Kotlin to avoid composite index issues)
        conn.collection("tbl_applications")
            .whereEqualTo("user_id", user.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                applicationsContainer.removeAllViews()

                val documents = snapshot.documents.sortedByDescending {
                    it.getTimestamp("applied_on")?.toDate()?.time ?: 0L
                }

                var pendingCount = 0
                var acceptedCount = 0
                var rejectedCount = 0

                documents.forEachIndexed { index, doc ->
                    val jobId = doc.getString("job_id").orEmpty()
                    val status = doc.getString("application_status").orEmpty().ifBlank { "Pending" }

                    when (status.lowercase()) {
                        "accepted" -> acceptedCount++
                        "rejected" -> rejectedCount++
                        else -> pendingCount++
                    }

                    //applied_on Data type: timestamp
                    val datetimestamp = doc.getTimestamp("applied_on")
                    val convertdate = datetimestamp?.toDate()
                    val formattedDate = if (convertdate != null) {
                        DateFormat.format("MMM dd, yyyy · hh:mm a", convertdate).toString()
                    } else {
                        "date"
                    }

                    val cardView = layoutInflater.inflate(
                        R.layout.activity_job_app_application_card_details,
                        applicationsContainer,
                        false
                    )

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    if (index < documents.lastIndex) {
                        params.bottomMargin = cardSpacingPx
                    }
                    cardView.layoutParams = params

                    val cardRoot = cardView.findViewById<CardView>(R.id.applicationCard_grp8)
                    val cardInitials = cardView.findViewById<CardView>(R.id.appInitialsCard_grp8)
                    val txtInitials = cardView.findViewById<TextView>(R.id.appInitialsText_grp8)
                    val txtJobTitle = cardView.findViewById<TextView>(R.id.appJobTitle_grp8)
                    val txtCompanyLocation = cardView.findViewById<TextView>(R.id.appCompanyLocation_grp8)
                    val txtAppliedDate = cardView.findViewById<TextView>(R.id.appAppliedDate_grp8)
                    val statusBadgeCard = cardView.findViewById<CardView>(R.id.appStatusBadgeCard_grp8)
                    val statusIcon = cardView.findViewById<ImageView>(R.id.appStatusIcon_grp8)
                    val txtStatus = cardView.findViewById<TextView>(R.id.appStatusText_grp8)

                    txtAppliedDate.text = "Applied $formattedDate"
                    txtStatus.text = status

                    //style status pill
                    when (status.lowercase()) {
                        "accepted" -> {
                            statusBadgeCard.setCardBackgroundColor(Color.parseColor("#E3EFE5"))
                            statusIcon.setColorFilter(Color.parseColor("#2F6B3A"))
                            txtStatus.setTextColor(Color.parseColor("#2F6B3A"))
                        }
                        "rejected" -> {
                            statusBadgeCard.setCardBackgroundColor(Color.parseColor("#F9E1E1"))
                            statusIcon.setColorFilter(Color.parseColor("#8C3232"))
                            txtStatus.setTextColor(Color.parseColor("#8C3232"))
                        }
                        else -> {
                            statusBadgeCard.setCardBackgroundColor(Color.parseColor("#FCF2C8"))
                            statusIcon.setColorFilter(Color.parseColor("#6B4226"))
                            txtStatus.setTextColor(Color.parseColor("#6B4226"))
                        }
                    }

                    //default placeholders while job details load
                    txtJobTitle.text = "Job Title"
                    txtCompanyLocation.text = "Company Name · Location"
                    txtInitials.text = "XX"

                    //query matching job details from tbl_job_listings
                    if (jobId.isNotEmpty()) {
                        conn.collection("tbl_job_listings")
                            .whereEqualTo("job_id", jobId)
                            .get()
                            .addOnSuccessListener { jobDocs ->
                                val jobDoc = jobDocs.documents.firstOrNull() ?: return@addOnSuccessListener
                                val jobTitle = jobDoc.getString("job_title").orEmpty()
                                val companyName = jobDoc.getString("company_name").orEmpty()
                                val location = jobDoc.getString("location").orEmpty()
                                val description = jobDoc.getString("description").orEmpty()
                                val salary = jobDoc.getString("salary").orEmpty()

                                txtJobTitle.text = jobTitle.ifBlank { "Job Title" }
                                txtCompanyLocation.text = listOf(companyName, location)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                    .ifBlank { "Company Name · Location" }

                                val words = companyName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
                                val initials = when {
                                    words.isEmpty() -> "XX"
                                    words.size == 1 -> words[0].take(2).uppercase()
                                    else -> "${words[0].first()}${words[1].first()}".uppercase()
                                }
                                txtInitials.text = initials

                                val palette = badgePalettes[Random.nextInt(badgePalettes.size)]
                                cardInitials.setCardBackgroundColor(Color.parseColor(palette.first))
                                txtInitials.setTextColor(Color.parseColor(palette.second))

                                cardRoot.setOnClickListener {
                                    val intent = Intent(this, JobApp_JobInfo::class.java).apply {
                                        putExtra("job_id", jobId)
                                        putExtra("company_name", companyName)
                                        putExtra("job_title", jobTitle)
                                        putExtra("location", location)
                                        putExtra("description", description)
                                        putExtra("salary", salary)
                                    }
                                    startActivity(intent)
                                }
                            }
                            .addOnFailureListener { e ->
                                Log.e("JobApp_Application", "Failed to load job $jobId", e)
                            }
                    }

                    applicationsContainer.addView(cardView)
                }

                txtPendingCount.text = pendingCount.toString()
                txtAcceptedCount.text = acceptedCount.toString()
                txtRejectedCount.text = rejectedCount.toString()
            }
            .addOnFailureListener { e ->
                Log.e("JobApp_Application", "Failed to load applications", e)
                txtPendingCount.text = "0"
                txtAcceptedCount.text = "0"
                txtRejectedCount.text = "0"
            }
    }
}
