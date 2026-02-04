package com.example.appointmentapp

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*
import android.widget.Toast
import android.widget.*

class ProfileActivity : AppCompatActivity() {

    private lateinit var firstNameEt: EditText
    private lateinit var lastNameEt: EditText
    private lateinit var birthDateEt: EditText
    private lateinit var phoneEt: EditText
    private lateinit var emailTv: TextView
    private lateinit var saveBtn: Button

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val backBtn: Button = findViewById(R.id.backBtn)
        backBtn.setOnClickListener {
            finish() // κλείνει την τρέχουσα activity και επιστρέφει
        }

        firstNameEt = findViewById(R.id.firstNameEt)
        lastNameEt = findViewById(R.id.lastNameEt)
        birthDateEt = findViewById(R.id.birthDateEt)
        phoneEt = findViewById(R.id.phoneEt)
        emailTv = findViewById(R.id.emailTv)
        saveBtn = findViewById(R.id.saveProfileBtn)

        loadProfile()

        saveBtn.setOnClickListener {
            saveProfile()
        }
    }

    private fun loadProfile() {
        val user = auth.currentUser ?: return
        emailTv.text = "Email: ${user.email}"

        db.collection("users")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    firstNameEt.setText(doc.getString("firstName"))
                    lastNameEt.setText(doc.getString("lastName"))
                    birthDateEt.setText(doc.getString("birthDate"))
                    phoneEt.setText(doc.getString("phone"))
                }
            }
    }

    private fun saveProfile() {
        val user = auth.currentUser ?: return

        val data = mapOf(
            "firstName" to firstNameEt.text.toString(),
            "lastName" to lastNameEt.text.toString(),
            "birthDate" to birthDateEt.text.toString(),
            "phone" to phoneEt.text.toString(),
            "email" to user.email
        )

        db.collection("users")
            .document(user.uid)
            .set(data)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.profile_saved), Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, getString(R.string.appointment_save_error), Toast.LENGTH_LONG).show()
            }
    }
}


