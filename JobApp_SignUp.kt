package com.example.holganza_handson

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class JobApp_SignUp : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_job_app_sign_up)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //show splash when signup opens
        val showSplash = intent.getBooleanExtra("show_splash", true)
        if (showSplash) {
            val splashIntent = Intent(this, JobApp_Splash::class.java).apply {
                putExtra("target_activity", "signup")
            }
            startActivity(splashIntent)
        }

        //views variables
        val edtFullName = findViewById<EditText>(R.id.fullNameInput_grp8)
        val edtEmail = findViewById<EditText>(R.id.emailInput_grp8)
        val edtContactNumber = findViewById<EditText>(R.id.contactNumberInput_grp8)
        val edtPassword = findViewById<EditText>(R.id.passwordInput_grp8)
        val imgTogglePassword = findViewById<ImageView>(R.id.togglePassword_grp8)
        val edtConfirmPassword = findViewById<EditText>(R.id.confirmPasswordInput_grp8)
        val imgToggleConfirmPassword = findViewById<ImageView>(R.id.toggleConfirmPassword_grp8)
        val edtResumeLink = findViewById<EditText>(R.id.resumeLinkInput_grp8)
        val btnCreateAccount = findViewById<Button>(R.id.createAccountButton_grp8)
        val txtLogInLink = findViewById<TextView>(R.id.logInLink_grp8)

        val passwordTypeface = edtPassword.typeface
        val confirmPasswordTypeface = edtConfirmPassword.typeface

        var isPasswordVisible = false
        var isConfirmPasswordVisible = false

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

        //toggle confirm password visibility
        imgToggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                edtConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                edtConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            edtConfirmPassword.typeface = confirmPasswordTypeface
            edtConfirmPassword.setSelection(edtConfirmPassword.text.length)
        }

        //redirect to login when clicked
        txtLogInLink.setOnClickListener {
            val intent = Intent(this, JobApp_Login::class.java)
            startActivity(intent)
        }

        //start authentication connection
        val auth = FirebaseAuth.getInstance()
        val conn = FirebaseFirestore.getInstance()

        btnCreateAccount.setOnClickListener {
            //user input
            val fullname = edtFullName.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val contact = edtContactNumber.text.toString().trim()
            val password = edtPassword.text.toString()

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    //uid
                    val uid = result.user!!.uid

                    conn.collection("tbl_users").document(uid).set(
                        mapOf(
                            //field to value
                            "user_id" to uid,
                            "fullname" to fullname,
                            "contact_number" to contact,
                            "email" to email,
                            "role" to "User"
                        )
                    ).addOnSuccessListener {
                        //pop up notif
                        Toast.makeText(this, "Account successfully created", Toast.LENGTH_SHORT).show()

                        //logout
                        auth.signOut()

                        //redirect to login
                        val intent = Intent(this, JobApp_Login::class.java)
                        startActivity(intent)
                    }
                }
        }
    }
}
