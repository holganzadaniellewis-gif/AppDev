package com.example.holganza_handson

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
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

        //views variables
        val vlayout = findViewById<LinearLayout>(R.id.jobListsContainer_grp8)
        val edtSearch = findViewById<EditText>(R.id.searchJobInput_grp8)
        val tabApplications = findViewById<LinearLayout>(R.id.navApplicationsTab_grp8)
        val tabProfile = findViewById<LinearLayout>(R.id.navProfileTab_grp8)

        //redirect to applications page when Applications tab is clicked
        tabApplications.setOnClickListener {
            val intent = Intent(this, JobApp_Application::class.java)
            startActivity(intent)
        }

        //redirect to profile page when Profile tab is clicked
        tabProfile.setOnClickListener {
            val intent = Intent(this, JobApp_UserProfile::class.java)
            startActivity(intent)
        }

        //color pairs for initials badge
        val badgePalettes = listOf(
            Pair("#DCEAF2", "#2E6F95"),
            Pair("#E3EFE5", "#2F6B3A"),
            Pair("#F7E8D0", "#6B4226"),
            Pair("#EFE3F5", "#5E3577"),
            Pair("#F9E1E1", "#8C3232")
        )

        //store loaded job documents
        var allJobs = listOf<DocumentSnapshot>()

        //read field safely
        fun getField(doc: DocumentSnapshot, vararg keys: String): String {
            for (key in keys) {
                val direct = doc.getString(key)?.replace('\u00A0', ' ')?.trim()
                if (!direct.isNullOrEmpty()) return direct
            }
            val data = doc.data ?: return ""
            for ((rawKey, rawVal) in data) {
                val cleanKey = rawKey.trim().lowercase()
                if (keys.any { cleanKey == it.lowercase() || cleanKey.contains(it.lowercase()) }) {
                    val strVal = rawVal?.toString()?.replace('\u00A0', ' ')?.trim()
                    if (!strVal.isNullOrEmpty()) return strVal
                }
            }
            return ""
        }

        //normalize spaces and casing
        fun normalizeText(value: String): String {
            return value
                .replace('\u00A0', ' ')
                .replace("\\s+".toRegex(), " ")
                .trim()
                .lowercase()
        }

        //render filtered job cards
        fun showJobs(query: String) {
            vlayout.removeAllViews()
            val keyword = normalizeText(query)

            val jobsToShow = if (keyword.isEmpty()) {
                allJobs
            } else {
                allJobs.filter { doc ->
                    val company = normalizeText(getField(doc, "company_name", "company"))
                    val title = normalizeText(getField(doc, "job_title", "title", "position"))
                    company.contains(keyword) || title.contains(keyword)
                }
            }

            val inflater = LayoutInflater.from(this)

            for (document in jobsToShow) {
                //initialize
                val template = inflater.inflate(R.layout.activity_job_app_job_card_details, vlayout, false)
                template.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )

                //variables for card, textViews, and initials badge
                val cardOffer = template.findViewById<CardView>(R.id.jobOfferCard_grp8)
                val cardinitials = template.findViewById<CardView>(R.id.companyInitialsCard_grp8)
                val txtinitials = template.findViewById<TextView>(R.id.companyInitialsText_grp8)
                val txtjobtitle = template.findViewById<TextView>(R.id.jobOfferTitle_grp8)
                val txtcompany = template.findViewById<TextView>(R.id.companyNameText_grp8)
                val txtlocation = template.findViewById<TextView>(R.id.jobLocationText_grp8)
                val txtdescription = template.findViewById<TextView>(R.id.jobDescriptionText_grp8)
                val txtsalary = template.findViewById<TextView>(R.id.jobSalaryText_grp8)

                //random color for initials container
                val palette = badgePalettes[Random.nextInt(badgePalettes.size)]
                cardinitials.setCardBackgroundColor(Color.parseColor(palette.first))
                txtinitials.setTextColor(Color.parseColor(palette.second))

                //read fields
                val jobId = getField(document, "job_id").ifEmpty { document.id }
                val companyName = getField(document, "company_name", "company")
                val jobTitle = getField(document, "job_title", "title", "position")
                val location = getField(document, "location")
                val description = getField(document, "description")
                val salary = getField(document, "salary")
                val requirements = (document.get("requirements") as? List<*>)
                    ?.mapNotNull { it?.toString()?.replace("\"", "")?.trim() }
                    ?.filter { it.isNotEmpty() }
                    ?: emptyList()

                //build company initials
                val words = companyName.split("\\s+".toRegex()).filter { it.isNotEmpty() }
                val initials = when {
                    words.isEmpty() -> "CN"
                    words.size == 1 -> words[0].take(2).uppercase()
                    else -> "${words[0].first()}${words[1].first()}".uppercase()
                }

                //display
                txtinitials.text = initials
                txtjobtitle.text = jobTitle.ifEmpty { "Untitled Position" }
                txtcompany.text = companyName.ifEmpty { "Unknown Company" }
                txtlocation.text = location.ifEmpty { "Location not specified" }

                if (description.isEmpty()) {
                    txtdescription.visibility = View.GONE
                } else {
                    txtdescription.visibility = View.VISIBLE
                    txtdescription.text = description
                }

                txtsalary.text = salary.ifEmpty { "Salary negotiable" }

                //open JobApp_JobInfo when card is clicked
                val openJobInfo = View.OnClickListener {
                    val intent = Intent(this, JobApp_JobInfo::class.java).apply {
                        putExtra("doc_id", document.id)
                        putExtra("job_id", jobId)
                        putExtra("company_name", companyName)
                        putExtra("job_title", jobTitle)
                        putExtra("location", location)
                        putExtra("description", description)
                        putExtra("salary", salary)
                        putStringArrayListExtra("requirements", ArrayList(requirements))
                    }
                    startActivity(intent)
                }

                cardOffer?.setOnClickListener(openJobInfo)
                template.setOnClickListener(openJobInfo)

                vlayout.addView(template)
            }

            vlayout.requestLayout()
        }

        //search bar text listener
        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                showJobs(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        //start connection
        val conn = FirebaseFirestore.getInstance()

        val txtLoggedInName = findViewById<TextView>(R.id.greetingNameText_grp8)
        //gets logged in user
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val fallback = user.displayName?.takeIf { it.isNotBlank() } ?: ""
            txtLoggedInName.text = fallback
            conn.collection("tbl_users").document(user.uid).get()
                .addOnSuccessListener { profile ->
                    txtLoggedInName.text = profile.getString("fullname")
                        ?.takeIf { it.isNotBlank() } ?: fallback
                }
        } else {
            txtLoggedInName.text = ""
        }

        //query
        conn.collection("tbl_job_listings").addSnapshotListener { documents, _ ->
            if (documents != null) {
                allJobs = documents.documents
                showJobs(edtSearch.text.toString())
            }
        }
    }
}
