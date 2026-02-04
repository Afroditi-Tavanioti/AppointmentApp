package com.example.appointmentapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.ArrayAdapter
import com.google.firebase.auth.FirebaseAuth
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.AdapterView
import android.widget.Spinner
import android.widget.EditText
import android.widget.Toast
import android.widget.Button
import android.view.View
import java.text.SimpleDateFormat
import java.util.*

class EditAppointmentActivity : AppCompatActivity() {

    private lateinit var providerSpinner: Spinner
    private lateinit var dateSpinner: Spinner
    private lateinit var timeSpinner: Spinner
    private lateinit var notesEt: EditText
    private lateinit var saveBtn: Button
    private lateinit var backBtn: Button

    private val db = FirebaseFirestore.getInstance()

    private lateinit var appointmentId: String
    private lateinit var currentAppointment: Appointment
    private var providersList = listOf<Provider>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_appointment)

        providerSpinner = findViewById(R.id.providerSpinner)
        dateSpinner = findViewById(R.id.dateSpinner)
        timeSpinner = findViewById(R.id.timeSpinner)
        notesEt = findViewById(R.id.notesEt)
        saveBtn = findViewById(R.id.updateBtn)
        backBtn = findViewById(R.id.backBtn)

        appointmentId = intent.getStringExtra("appointmentId") ?: return

        loadAppointment()

        saveBtn.setOnClickListener {
            updateAppointment()
        }
        backBtn.setOnClickListener { finish() }
    }

    private fun loadAppointment() {
        db.collection("appointments")
            .document(appointmentId)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) return@addOnSuccessListener

                currentAppointment = doc.toObject(Appointment::class.java)!!
                    .copy(appointmentId = doc.id)

                notesEt.setText(currentAppointment.notes)

                loadProviders() // ⬅️ αφού έχουμε serviceId
            } .addOnFailureListener {
                Toast.makeText(this, "Σφάλμα φόρτωσης ραντεβού", Toast.LENGTH_LONG).show()
                finish()
            }
    }
    private fun loadProviders() {
        db.collection("providers")
            .whereEqualTo("serviceId", currentAppointment.serviceId)
            .get()
            .addOnSuccessListener { result ->

                providersList = result.map { it.toObject(Provider::class.java) }
                //val names = providersList.map { it.nameKey }
                val names = providersList.map {
                    getLocalizedString(it.nameKey)
                }


                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    names
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                providerSpinner.adapter = adapter

                val index =
                    providersList.indexOfFirst { it.nameKey == currentAppointment.providerNameKey }
                if (index >= 0) providerSpinner.setSelection(index)

                providerSpinner.onItemSelectedListener =
                    object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parent: AdapterView<*>,
                            view: View?,
                            position: Int,
                            id: Long
                        ) {
                            updateDaySpinner(providersList[position])
                        }

                        override fun onNothingSelected(parent: AdapterView<*>) {}
                    }
            }
    }
    // ---------------- DAYS ----------------
    private fun updateDaySpinner(provider: Provider) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            provider.availableDays
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dateSpinner.adapter = adapter

        val dayIndex =
            provider.availableDays.indexOf(currentAppointment.date)
        if (dayIndex >= 0) dateSpinner.setSelection(dayIndex)

        dateSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    updateTimeSpinner(provider)
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
    }

    // ---------------- HOURS ----------------
    private fun updateTimeSpinner(provider: Provider) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            provider.availableHours
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        timeSpinner.adapter = adapter

        val timeIndex =
            provider.availableHours.indexOf(currentAppointment.time)
        if (timeIndex >= 0) timeSpinner.setSelection(timeIndex)
    }

    // ---------------- UPDATE ----------------
    private fun updateAppointment() {
        //val providerName = providerSpinner.selectedItem.toString()
        val selectedIndex = providerSpinner.selectedItemPosition
        val providerNameKey = providersList[selectedIndex].nameKey

        val day = dateSpinner.selectedItem.toString()
        val time = timeSpinner.selectedItem.toString()
        val notes = notesEt.text.toString()

        // Παρελθόν
        if (isPastDate(day, time)) {
            Toast.makeText(this, getString(R.string.error_past_appointment), Toast.LENGTH_LONG).show()
            return
        }

        // Provider διαθέσιμος
        val provider = providersList.find { it.nameKey == providerNameKey }
        if (provider == null || !provider.availableDays.contains(day)) {
            Toast.makeText(this,   getString(R.string.error_provider_not_available), Toast.LENGTH_LONG).show()
            return
        }

        // Διπλό ραντεβού
        db.collection("appointments")
            .whereEqualTo("providerNameKey", providerNameKey)
            .whereEqualTo("date", day)
            .whereEqualTo("time", time)
            .get()
            .addOnSuccessListener { result ->

                val conflict =
                    result.any { it.id != currentAppointment.appointmentId }

                if (conflict) {
                    Toast.makeText(
                        this,
                        getString(R.string.error_double_appointment),
                        Toast.LENGTH_LONG
                    ).show()
                    return@addOnSuccessListener
                }

                //  Update
                val data = hashMapOf<String, Any>(
                    "providerNameKey" to providerNameKey,
                    "date" to day,
                    "time" to time,
                    "notes" to notes
                )

                db.collection("appointments")
                    .document(currentAppointment.appointmentId)
                    .update(data)
                    .addOnSuccessListener {
                        Toast.makeText(this, getString(R.string.appointment_updated), Toast.LENGTH_SHORT).show()
                        finish()
                    }.addOnFailureListener {
                        Toast.makeText(this, getString(R.string.load_error), Toast.LENGTH_LONG).show()
                    }
            }
    }

    // ---------------- HELPERS ----------------
    private fun isPastDate(date: String, time: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val appointmentDate = sdf.parse("$date $time")
            appointmentDate.before(Date())
        } catch (e: Exception) {
            true
        }
    }
}


