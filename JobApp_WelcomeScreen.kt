package com.example.holganza_handson

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class JobApp_WelcomeScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_welcome_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //show splash when welcome screen opens
        val showSplash = intent.getBooleanExtra("show_splash", true)
        if (showSplash) {
            val splashIntent = Intent(this, JobApp_Splash::class.java)
            startActivity(splashIntent)
            finish()
            return
        }

        val btnGetStarted = findViewById<MaterialButton>(R.id.getStartedButton_grp8)
        val txtLogin = findViewById<TextView>(R.id.welcomeLogin_grp8)

        btnGetStarted.setOnClickListener {
            val intent = Intent(this, JobApp_SignUp::class.java)
            startActivity(intent)
        }

        txtLogin.setOnClickListener {
            val intent = Intent(this, JobApp_Login::class.java)
            startActivity(intent)
        }
    }
}
