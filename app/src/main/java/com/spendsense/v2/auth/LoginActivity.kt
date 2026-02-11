package com.spendsense.v2.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.spendsense.v2.dashboard.DashboardActivity
import com.spendsense.v2.databinding.ActivityLoginBinding
import com.spendsense.v2.utils.FirestoreTracker

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.btnLogin.setOnClickListener {

            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->

                    val uid = result.user?.uid ?: return@addOnSuccessListener
                    val firestore = FirebaseFirestore.getInstance()

                    // 🔥 ENSURE USER PROFILE EXISTS
                    firestore.collection("users")
                        .document(uid)
                        .get()
                        .addOnSuccessListener { doc ->

                            if (!doc.exists()) {

                                val userData = hashMapOf(
                                    "fullName" to (result.user?.displayName ?: "User"),

                                    "email" to email,
                                    "phone" to "",
                                    "address" to "",
                                    "occupation" to "",
                                    "createdAt" to System.currentTimeMillis()
                                )

                                firestore.collection("users")
                                    .document(uid)
                                    .set(userData)
                            }
                            FirestoreTracker.trackLogin()

                            startActivity(Intent(this, DashboardActivity::class.java))
                            finish()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                }
        }

        binding.tvCreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
