package com.example.holganza_handson

import android.os.Bundle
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
import android.content.Intent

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
        val imgBack = findViewById<ImageView>(R.id.backButton_dlh)
        val edtFullName = findViewById<EditText>(R.id.fullNameInput_dlh)
        val edtEmail = findViewById<EditText>(R.id.emailInput_dlh)
        val edtContactNumber = findViewById<EditText>(R.id.contactNumberInput_dlh)
        val edtPassword = findViewById<EditText>(R.id.passwordInput_dlh)
        val imgTogglePassword = findViewById<ImageView>(R.id.togglePassword_dlh)
        val edtConfirmPassword = findViewById<EditText>(R.id.confirmPasswordInput_dlh)
        val imgToggleConfirmPassword = findViewById<ImageView>(R.id.toggleConfirmPassword_dlh)
        val edtResumeLink = findViewById<EditText>(R.id.resumeLinkInput_dlh)
        val btnCreateAccount = findViewById<Button>(R.id.createAccountButton_dlh)
        val txtLogInLink = findViewById<TextView>(R.id.logInLink_dlh)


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

                        //logut
                        auth.signOut()

                        //redirect to login
                        val intent = Intent(this, JobApp_Login::class.java)
                        startActivity(intent)
                    }
                }
        }
    }
}
