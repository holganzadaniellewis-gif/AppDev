package com.example.holganza_handson

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class JobApp_JobLists : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_job_lists)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val vlayout = findViewById<LinearLayout>(R.id.jobListsContainer_dlh)

        val badgePalettes = listOf(
            Pair("#DCEAF2", "#2E6F95"),
            Pair("#E3EFE5", "#2F6B3A"),
            Pair("#F7E8D0", "#6B4226"),
            Pair("#EFE3F5", "#5E3577"),
            Pair("#F9E1E1", "#8C3232")
        )

        //start connection
        val conn = FirebaseFirestore.getInstance()

        //query
        conn.collection("tbl_job_listings").addSnapshotListener { documents, exception ->
            vlayout.removeAllViews()

            if (documents != null) {
                for (document in documents) {
                    //initialize
                    val inflater = LayoutInflater.from(this)
                    //template .inflate("from what xml", "to what view", "false")
                    val template = inflater.inflate(R.layout.activity_job_app_job_card_details, vlayout, false)

                    //variables for textViews and initials card
                    val cardinitials = template.findViewById<CardView>(R.id.companyInitialsCard_dlh)
                    val txtinitials = template.findViewById<TextView>(R.id.companyInitialsText_dlh)
                    val txtjobtitle = template.findViewById<TextView>(R.id.jobOfferTitle_dlh)
                    val txtcompany = template.findViewById<TextView>(R.id.companyNameText_dlh)
                    val txtlocation = template.findViewById<TextView>(R.id.jobLocationText_dlh)
                    val txtdescription = template.findViewById<TextView>(R.id.jobDescriptionText_dlh)
                    val txtsalary = template.findViewById<TextView>(R.id.jobSalaryText_dlh)

                    //random color for initials container
                    val palette = badgePalettes[Random.nextInt(badgePalettes.size)]
                    cardinitials.setCardBackgroundColor(Color.parseColor(palette.first))
                    txtinitials.setTextColor(Color.parseColor(palette.second))

                    //display
                    val companyName = document.getString("company_name").orEmpty()
                    val words = companyName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
                    val initials = when {
                        words.isEmpty() -> "CN"
                        words.size == 1 -> words[0].take(2).uppercase()
                        else -> "${words[0].first()}${words[1].first()}".uppercase()
                    }

                    txtinitials.text = initials
                    txtjobtitle.text = document.getString("job_title")
                    txtcompany.text = companyName
                    txtlocation.text = document.getString("location")
                    txtdescription.text = document.getString("description")
                    txtsalary.text = document.getString("salary")

                    vlayout.addView(template)
                }
            }
        }
    }
}
