package com.example.holganza_handson

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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

        //start connection
        val conn = FirebaseFirestore.getInstance()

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

        //back button click
        btnBack.setOnClickListener {
            val intent = Intent(this, JobApp_JobLists::class.java)
            startActivity(intent)
            finish()
        }
    }
}
