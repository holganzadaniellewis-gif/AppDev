package com.example.holganza_handson

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class JobApp_Login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //views variables
        val edtEmail = findViewById<EditText>(R.id.loginEmailInput_grp8)
        val edtPassword = findViewById<EditText>(R.id.loginPasswordInput_grp8)
        val imgTogglePassword = findViewById<ImageView>(R.id.toggleLoginPassword_grp8)
        val txtForgotPassword = findViewById<TextView>(R.id.forgotPasswordLink_grp8)
        val btnLogIn = findViewById<Button>(R.id.logInButton_grp8)
        val btnGoogleSignIn = findViewById<LinearLayout>(R.id.googleSignInButton_grp8)
        val txtCreateOne = findViewById<TextView>(R.id.createOneLink_grp8)

        val passwordTypeface = edtPassword.typeface
        var isPasswordVisible = false

        //toggle password visibility
        imgTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                edtPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                edtPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            edtPassword.typeface = passwordTypeface
            edtPassword.setSelection(edtPassword.text.length)
        }

        //redirect to sign up when create one is clicked
        txtCreateOne.setOnClickListener {
            val intent = Intent(this, JobApp_SignUp::class.java)
            startActivity(intent)
        }

        //start auth
        val auth = FirebaseAuth.getInstance()

        btnLogIn.setOnClickListener {
            //user inputs
            val emailsn = edtEmail.text.toString().trim()
            val passwordsn = edtPassword.text.toString()

            //check empty fields
            if (emailsn.isEmpty() || passwordsn.isEmpty()) {
                if (emailsn.isEmpty()) {
                    edtEmail.error = "Email is required"
                }
                if (passwordsn.isEmpty()) {
                    edtPassword.error = "Password is required"
                }
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(emailsn, passwordsn)
                .addOnSuccessListener {
                    //pop up notif
                    Toast.makeText(this, "Login successfully", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, JobApp_JobLists::class.java)
                    startActivity(intent)
                }
                .addOnFailureListener {
                    Toast.makeText(this, "This account does not exist", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
