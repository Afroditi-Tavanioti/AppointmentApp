package com.example.appointmentapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Button
import java.util.*
import android.widget.Toast
import android.content.Intent
import android.widget.TextView
import android.app.AlertDialog





class AppointmentDetailsActivity : AppCompatActivity() {

        private lateinit var db: FirebaseFirestore
        private lateinit var appointmentId: String

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_appointment_details)

            val backBtn: Button = findViewById(R.id.backBtn)
            backBtn.setOnClickListener {
                finish() // κλείνει την τρέχουσα activity και επιστρέφει
            }

            db = FirebaseFirestore.getInstance()

            appointmentId = intent.getStringExtra("appointmentId") ?: return

            val serviceNameKey = intent.getStringExtra("serviceNameKey")
            val providerNameKey = intent.getStringExtra("providerNameKey")

            val serviceName = serviceNameKey?.let { getLocalizedString(it) }
            val providerName = providerNameKey?.let { getLocalizedString(it) }


            val date = intent.getStringExtra("date")
            val time = intent.getStringExtra("time")
            val notes = intent.getStringExtra("notes")
            val cost = intent.getDoubleExtra("cost", 0.0)

            findViewById<TextView>(R.id.tvServiceName)
                .text = getString(R.string.label_service, serviceName ?: "")

            findViewById<TextView>(R.id.tvProvider)
                .text = getString(R.string.label_provider, providerName ?: "")

            findViewById<TextView>(R.id.tvDate).text = getString(R.string.label_date, date)
            findViewById<TextView>(R.id.tvTime).text = getString(R.string.label_time, time)
            findViewById<TextView>(R.id.tvNotes).text = getString(R.string.label_notes, notes)
            findViewById<TextView>(R.id.tvCost).text =  getString(R.string.label_cost, cost)

            findViewById<Button>(R.id.btnCancel).setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle(getString(R.string.cancel))
                    .setMessage(getString(R.string.cancel_message))
                    .setPositiveButton(getString(R.string.yes)) { _, _ ->
                        cancelAppointment()
                    }
                    .setNegativeButton(getString(R.string.no), null)
                    .show()

            }

            findViewById<Button>(R.id.btnEdit).setOnClickListener {
                editAppointment()
            }
        }
        private fun cancelAppointment() {
            db.collection("appointments").document(appointmentId)
                .delete()
                .addOnSuccessListener {
                    Toast.makeText(this,  getString(R.string.appointment_cancelled), Toast.LENGTH_SHORT).show()
                    finish()
                }.addOnFailureListener {
                    Toast.makeText(this, getString(R.string.cancel_failed), Toast.LENGTH_LONG).show()
                }
        }

    private fun editAppointment() {
        val intent = Intent(this, EditAppointmentActivity::class.java)
        intent.putExtra("appointmentId", appointmentId)
        startActivity(intent)
    }
}
