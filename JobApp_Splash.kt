package com.example.holganza_handson

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class JobApp_Splash : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //views variables
        val txtAppName = findViewById<TextView>(R.id.splashAppNameText_grp8)

        //style "Buhay" in gold
        val fullTitle = "HanapBuhay"
        val spannableTitle = SpannableString(fullTitle)
        val buhayStart = fullTitle.indexOf("Buhay")
        if (buhayStart >= 0) {
            spannableTitle.setSpan(
                ForegroundColorSpan(Color.parseColor("#E5A91C")),
                buhayStart,
                fullTitle.length,
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        txtAppName.text = spannableTitle

        //get target screen
        val targetActivity = intent.getStringExtra("target_activity").orEmpty()

        //navigate after splash delay
        Handler(Looper.getMainLooper()).postDelayed({
            val nextIntent = if (targetActivity == "signup") {
                Intent(this, JobApp_SignUp::class.java).apply {
                    putExtra("show_splash", false)
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
            } else {
                Intent(this, JobApp_Login::class.java)
            }
            startActivity(nextIntent)
            finish()
        }, 5000)
    }
}
