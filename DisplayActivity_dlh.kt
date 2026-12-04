package com.example.holganza_handson

import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.snapshots
import android.view.LayoutInflater
import android.text.format.DateFormat
import android.content.Intent
class DisplayActivity_dlh : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_display_dlh)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val vlayout = findViewById<LinearLayout>(R.id.vlayout)
        val layoutcreate = findViewById<LinearLayout>(R.id.btnCreatePost)

        layoutcreate.setOnClickListener {
            val newintent = Intent(this, HandOn1::class.java)
            startActivity(newintent)
        }

        //start connection
        val conn = FirebaseFirestore.getInstance()

        //query
        conn.collection("tbl_posts").addSnapshotListener { documents, exception ->
            vlayout.removeAllViews()

            if (documents != null) {
                for (document  in documents) {
                    //initialize
                    val inflater = LayoutInflater.from(this)
                    //template .inflate("from what xml", "to what view", "false")
                    val template = inflater.inflate(R.layout.activity_post_dlh, vlayout, false)

                    //variables for  textViews
                    val txtcontent = template.findViewById<TextView>(R.id.textView2_dlh)
                    val txtusername = template.findViewById<TextView>(R.id.txtUsername_dlh)
                    val txtdate = template.findViewById<TextView>(R.id.txtDate_dlh)
                    val txtlikes = template.findViewById<TextView>(R.id.txtLikes_dlh)
                    val txtcomments = template.findViewById<TextView>(R.id.txtComments_dlh)


                    //diplay
                    txtcontent.text = document.getString("contentdlh")
                    txtusername.text = document.getString("useriddlh")
                    txtlikes.text = document.getLong("nooflikesdlh").toString()
                    txtcomments.text = document.getLong("noofcommentsdlh").toString()

                    //createdate Data type: timestamp
                    val datetimestamp = document.getTimestamp("createdatedlh")
                    //createdate Data type: date
                    val convertdate = datetimestamp?.toDate()

                    if(convertdate != null) {
                        txtdate.text = DateFormat.format("MMM dd \n hh:mm:ss", convertdate)
                    }

                    vlayout.addView(template)
                }
            }
        }
    }
}
