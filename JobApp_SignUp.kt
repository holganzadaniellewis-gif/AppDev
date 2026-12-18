package com.example.holganza_handson

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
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

        fun isValidResumeUrl(link: String): Boolean {
            val normalized = if (link.startsWith("http://", true) || link.startsWith("https://", true)) {
                link
            } else {
                "https://$link"
            }
            return Patterns.WEB_URL.matcher(normalized).matches()
        }

        btnCreateAccount.setOnClickListener {
            //clear previous errors
            edtFullName.error = null
            edtEmail.error = null
            edtContactNumber.error = null
            edtPassword.error = null
            edtConfirmPassword.error = null
            edtResumeLink.error = null

            //user input
            val fullname = edtFullName.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val contact = edtContactNumber.text.toString().trim()
            val password = edtPassword.text.toString()
            val confirmPassword = edtConfirmPassword.text.toString()
            val rawResumeLink = edtResumeLink.text.toString().trim()

            var hasError = false

            if (fullname.isEmpty()) {
                edtFullName.error = "Full name is required"
                if (!hasError) edtFullName.requestFocus()
                hasError = true
            } else if (fullname.length < 2) {
                edtFullName.error = "Enter at least 2 characters"
                if (!hasError) edtFullName.requestFocus()
                hasError = true
            }

            if (email.isEmpty()) {
                edtEmail.error = "Email is required"
                if (!hasError) edtEmail.requestFocus()
                hasError = true
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.error = "Enter a valid email address"
                if (!hasError) edtEmail.requestFocus()
                hasError = true
            }

            val digitsOnlyContact = contact.filter { it.isDigit() }
            if (contact.isEmpty()) {
                edtContactNumber.error = "Contact number is required"
                if (!hasError) edtContactNumber.requestFocus()
                hasError = true
            } else if (digitsOnlyContact.length < 10 || digitsOnlyContact.length > 13) {
                edtContactNumber.error = "Enter a valid contact number"
                if (!hasError) edtContactNumber.requestFocus()
                hasError = true
            }

            if (password.isEmpty()) {
                edtPassword.error = "Password is required"
                if (!hasError) edtPassword.requestFocus()
                hasError = true
            } else if (password.length < 6) {
                edtPassword.error = "Password must be at least 6 characters"
                if (!hasError) edtPassword.requestFocus()
                hasError = true
            }

            if (confirmPassword.isEmpty()) {
                edtConfirmPassword.error = "Confirm your password"
                if (!hasError) edtConfirmPassword.requestFocus()
                hasError = true
            } else if (password != confirmPassword) {
                edtConfirmPassword.error = "Passwords do not match"
                if (!hasError) edtConfirmPassword.requestFocus()
                hasError = true
            }

            val resumeLink = if (rawResumeLink.isEmpty()) {
                ""
            } else if (!isValidResumeUrl(rawResumeLink)) {
                edtResumeLink.error = "Enter a valid resume link (e.g. drive.google.com/...)"
                if (!hasError) edtResumeLink.requestFocus()
                hasError = true
                rawResumeLink
            } else if (rawResumeLink.startsWith("http://", true) || rawResumeLink.startsWith("https://", true)) {
                rawResumeLink
            } else {
                "https://$rawResumeLink"
            }

            if (hasError) {
                Toast.makeText(this, "Please fix the highlighted fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnCreateAccount.isEnabled = false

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
                            "resume_link" to resumeLink
                        )
                    ).addOnSuccessListener {
                        //pop up notif
                        Toast.makeText(this, "Account successfully created", Toast.LENGTH_SHORT).show()

                        //logout
                        auth.signOut()

                        //redirect to login
                        val intent = Intent(this, JobApp_Login::class.java)
                        startActivity(intent)
                        finish()
                    }.addOnFailureListener { e ->
                        btnCreateAccount.isEnabled = true
                        Toast.makeText(this, "Failed to save profile: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    btnCreateAccount.isEnabled = true
                    Toast.makeText(this, "Sign up failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
