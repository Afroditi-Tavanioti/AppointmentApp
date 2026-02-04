package com.example.appointmentapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ArrayAdapter
import com.google.firebase.auth.FirebaseAuth
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.AdapterView
import android.widget.Spinner
import android.view.View
import android.widget.Button
import java.util.*
import java.text.SimpleDateFormat
import android.widget.Toast
import java.util.Calendar
import java.util.Locale
import android.content.Intent
class AppointmentsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var appointmentsRecycler: RecyclerView
    private lateinit var appointmentAdapter: AppointmentAdapter
    private lateinit var filterSpinner: Spinner

    private var allAppointments = mutableListOf<Appointment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_appointments)

        val backBtn: Button = findViewById(R.id.backBtn)
        backBtn.setOnClickListener {
            finish() // κλείνει την τρέχουσα activity και επιστρέφει
        }

        auth = FirebaseAuth.getInstance()

        appointmentsRecycler = findViewById(R.id.appointmentsRecycler)
        filterSpinner = findViewById(R.id.filterSpinner)

        appointmentAdapter = AppointmentAdapter(allAppointments){ appointment ->

            val intent = Intent(this, AppointmentDetailsActivity::class.java)
            intent.putExtra("appointmentId", appointment.appointmentId)
            intent.putExtra("serviceNameKey", appointment.serviceNameKey)
            intent.putExtra("providerNameKey", appointment.providerNameKey)
            intent.putExtra("date", appointment.date)
            intent.putExtra("time", appointment.time)
            intent.putExtra("notes", appointment.notes)
            intent.putExtra("cost", appointment.cost)
            intent.putExtra("status", appointment.status)

            startActivity(intent)
        }
        appointmentsRecycler.layoutManager = LinearLayoutManager(this)
        appointmentsRecycler.adapter = appointmentAdapter

        setupFilterSpinner()
        loadAppointments()
    }
    override fun onResume() {
        super.onResume()
        loadAppointments()
    }
    private fun setupFilterSpinner() {
        val options = listOf( getString(R.string.filter_all),
            getString(R.string.filter_today),
            getString(R.string.filter_week),
            getString(R.string.filter_month))

        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        filterSpinner.adapter = spinnerAdapter

        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                //val filter = parent.getItemAtPosition(position).toString()
                loadAppointments(position)
                //adapter.updateList(filtered)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadAppointments(filterPosition: Int = 0) {
        val userId = auth.currentUser?.uid ?: return


        db.collection("appointments")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                val appointments = result.map { doc ->
                    val appt = doc.toObject(Appointment::class.java)
                    appt.copy(appointmentId = doc.id) // βάζουμε το Firestore documentId
                }

                // Φιλτράρισμα ανά επιλογή Spinner
                val filteredAppointments = when (filterPosition) {
                    1 -> filterByDay(appointments)
                    2 -> filterByWeek(appointments)
                    3 -> filterByMonth(appointments)
                    else -> appointments // "Όλα"
                }

                // Ενημερώνουμε τον adapter
                allAppointments.clear()
                allAppointments.addAll(filteredAppointments)
                appointmentAdapter.notifyDataSetChanged()

            }
            .addOnFailureListener {
                Toast.makeText(this,  getString(R.string.load_error), Toast.LENGTH_LONG).show()
            }
    }

    // Φιλτράρισμα για σημερινή ημέρα
    private fun filterByDay(appointments: List<Appointment>): List<Appointment> {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return appointments.filter { it.date == todayStr }
    }

    // Φιλτράρισμα για τρέχουσα εβδομάδα
    private fun filterByWeek(appointments: List<Appointment>): List<Appointment> {
        val cal = Calendar.getInstance()
        val currentWeek = cal.get(Calendar.WEEK_OF_YEAR)
        val currentYear = cal.get(Calendar.YEAR)

        return appointments.filter {
            try {
                val apptDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it.date)
                val apptCal = Calendar.getInstance()
                apptCal.time = apptDate!!
                val week = apptCal.get(Calendar.WEEK_OF_YEAR)
                val year = apptCal.get(Calendar.YEAR)
                week == currentWeek && year == currentYear
            } catch (e: Exception) {
                false
            }
        }
    }

    // Φιλτράρισμα για τρέχοντα μήνα
    private fun filterByMonth(appointments: List<Appointment>): List<Appointment> {
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        return appointments.filter {
            try {
                val apptDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it.date)
                val apptCal = Calendar.getInstance()
                apptCal.time = apptDate!!
                val month = apptCal.get(Calendar.MONTH)
                val year = apptCal.get(Calendar.YEAR)
                month == currentMonth && year == currentYear
            } catch (e: Exception) {
                false
            }
        }
    }
}

