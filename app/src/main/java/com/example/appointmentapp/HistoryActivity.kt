package com.example.appointmentapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.TextView

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
class HistoryActivity : AppCompatActivity() {
    private val db = FirebaseFirestore.getInstance()
    private lateinit var recycler: RecyclerView
    private lateinit var summaryText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        recycler = findViewById(R.id.historyRecycler)
        summaryText = findViewById(R.id.summaryText)

        recycler.layoutManager = LinearLayoutManager(this)

        loadAppointments()
    }

    private fun loadAppointments() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("appointments")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->

                val list = result.map { doc ->
                    Appointment(
                        appointmentId = doc.id,
                        userId = doc.getString("userId") ?: "",
                        serviceId = doc.getString("serviceId") ?: "",
                        serviceNameKey = doc.getString("serviceNameKey") ?: "",
                        providerNameKey = doc.getString("providerNameKey") ?: "",
                        date = doc.getString("date") ?: "",
                        time = doc.getString("time") ?: "",
                        duration = (doc.getLong("duration") ?: 0).toInt(),
                        cost = (doc.getDouble("cost") ?: 0.0),
                        notes = doc.getString("notes") ?: "",
                        status = doc.getString("status") ?: "active"
                    )
                }
            }
    }
}