package com.example.holganza_handson

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.format.DateFormat
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class JobApp_JobInfo : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_job_info)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //views variables
        val btnBack = findViewById<ImageView>(R.id.jobInfoBackButton_grp8)
        val cardInitials = findViewById<CardView>(R.id.jobInfoInitialsCard_grp8)
        val txtInitials = findViewById<TextView>(R.id.jobInfoInitialsText_grp8)
        val txtCompany = findViewById<TextView>(R.id.jobInfoCompanyName_grp8)
        val txtLocation = findViewById<TextView>(R.id.jobInfoLocation_grp8)
        val txtTitle = findViewById<TextView>(R.id.jobInfoTitle_grp8)
        val txtSalary = findViewById<TextView>(R.id.jobInfoSalary_grp8)
        val txtDescription = findViewById<TextView>(R.id.jobInfoDescription_grp8)
        val txtRequirements = findViewById<TextView>(R.id.jobInfoRequirements_grp8)
        val btnSendResume = findViewById<MaterialButton>(R.id.sendResumeButton_grp8)

        //color pairs for initials badge
        val badgePalettes = listOf(
            Pair("#DCEAF2", "#2E6F95"),
            Pair("#E3EFE5", "#2F6B3A"),
            Pair("#F7E8D0", "#6B4226"),
            Pair("#EFE3F5", "#5E3577"),
            Pair("#F9E1E1", "#8C3232")
        )

        //get data from intent
        val jobId = intent.getStringExtra("job_id").orEmpty()
        val companyName = intent.getStringExtra("company_name").orEmpty()
        val jobTitle = intent.getStringExtra("job_title").orEmpty()
        val location = intent.getStringExtra("location").orEmpty()
        val description = intent.getStringExtra("description").orEmpty()
        val salary = intent.getStringExtra("salary").orEmpty()

        //build company initials
        val words = companyName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        val initials = when {
            words.isEmpty() -> "XX"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> "${words[0].first()}${words[1].first()}".uppercase()
        }

        //random color for initials container
        val palette = badgePalettes[Random.nextInt(badgePalettes.size)]
        cardInitials.setCardBackgroundColor(Color.parseColor(palette.first))
        txtInitials.setTextColor(Color.parseColor(palette.second))

        //display
        txtInitials.text = initials
        txtCompany.text = companyName
        txtLocation.text = location
        txtTitle.text = jobTitle
        txtSalary.text = salary
        txtDescription.text = description

        //start authentication and firestore connections
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()
        val user = auth.currentUser

        //helper to switch button into applied/pending state
        fun setAppliedPendingState() {
            btnSendResume.isEnabled = false
            btnSendResume.text = "Applied · Pending review"
            btnSendResume.setTextColor(Color.parseColor("#2F6B3A"))
            btnSendResume.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E3EFE5"))
            btnSendResume.iconTint = ColorStateList.valueOf(Color.parseColor("#2F6B3A"))
        }

        //query existing application
        if (user != null && jobId.isNotEmpty()) {
            conn.collection("tbl_applications")
                .whereEqualTo("user_id", user.uid)
                .whereEqualTo("job_id", jobId)
                .get()
                .addOnSuccessListener { documents ->
                    val document = documents.documents.firstOrNull()
                    if (document != null) {
                        //applied_on Data type: timestamp
                        val datetimestamp = document.getTimestamp("applied_on")
                        //applied_on Data type: date
                        val convertdate = datetimestamp?.toDate()
                        if (convertdate != null) {
                            val formattedAppliedDate = DateFormat.format("MMM dd \n hh:mm:ss", convertdate)
                        }
                        setAppliedPendingState()
                    }
                }
        }

        //query requirements
        if (jobId.isNotEmpty()) {
            conn.collection("tbl_job_listings")
                .whereEqualTo("job_id", jobId)
                .get()
                .addOnSuccessListener { documents ->
                    val doc = documents.documents.firstOrNull()
                    val reqList = (doc?.get("requirements") as? List<*>)
                        ?.mapNotNull { it?.toString()?.replace("\"", "")?.trim() }
                        ?.filter { it.isNotEmpty() }
                        .orEmpty()

                    if (reqList.isNotEmpty()) {
                        txtRequirements.text = reqList.joinToString("\n") { "✓ $it" }
                    }
                }
        }

        //send my resume button -> open bottom sheet confirmation
        btnSendResume.setOnClickListener {
            if (user == null) {
                Toast.makeText(this, "Please log in first to apply", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dialog = BottomSheetDialog(this)
            val sheetView = layoutInflater.inflate(R.layout.activity_job_app_send_resume, null)
            dialog.setContentView(sheetView)

            val txtSheetSubtitle = sheetView.findViewById<TextView>(R.id.sheetSubtitleText_grp8)
            val txtSheetResumeUrl = sheetView.findViewById<TextView>(R.id.sheetResumeUrlText_grp8)
            val btnSheetSend = sheetView.findViewById<Button>(R.id.sheetSendButton_grp8)
            val txtSheetCancel = sheetView.findViewById<TextView>(R.id.sheetCancelButton_grp8)

            txtSheetSubtitle.text = "You're applying for $jobTitle at $companyName."

            //query user's resume_link
            conn.collection("tbl_users").document(user.uid).get()
                .addOnSuccessListener { profile ->
                    val resumeLink = profile.getString("resume_link")?.takeIf { it.isNotBlank() }
                    txtSheetResumeUrl.text = resumeLink ?: "No resume link on file"
                }

            txtSheetCancel.setOnClickListener {
                dialog.dismiss()
            }

            btnSheetSend.setOnClickListener {
                btnSheetSend.isEnabled = false

                //insert application record into tbl_applications
                val appliedTimestamp = Timestamp.now()
                val docRef = conn.collection("tbl_applications").document()
                conn.collection("tbl_applications").document(docRef.id).set(
                    mapOf(
                        "application_id" to docRef.id,
                        "user_id" to user.uid,
                        "job_id" to jobId,
                        "application_status" to "Pending",
                        "applied_on" to appliedTimestamp
                    )
                ).addOnSuccessListener {
                    dialog.dismiss()
                    setAppliedPendingState()

                    Snackbar.make(
                        findViewById(R.id.main),
                        "Application sent!",
                        Snackbar.LENGTH_LONG
                    )
                        .setAction("VIEW") {
                            val intent = Intent(this, JobApp_Application::class.java)
                            startActivity(intent)
                        }
                        .setActionTextColor(Color.parseColor("#E5A91C"))
                        .show()
                }.addOnFailureListener { e ->
                    btnSheetSend.isEnabled = true
                    Toast.makeText(
                        this,
                        "Failed to send application: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            dialog.show()
        }

        //back button click
        btnBack.setOnClickListener {
            val intent = Intent(this, JobApp_JobLists::class.java)
            startActivity(intent)
            finish()
        }
    }
}
