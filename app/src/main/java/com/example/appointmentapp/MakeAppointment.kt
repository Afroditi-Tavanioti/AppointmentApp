package com.example.appointmentapp

import android.os.Bundle
import android.util.Log
import android.widget.*
import com.example.appointmentapp.Appointment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*
import androidx.appcompat.app.AppCompatActivity

/**
 * Δημιουργία ραντεβού
 * Ο χρήστης πρέπει να επιλέξει ημερομηνία, ώρα και να αφήσει σημειώσεις (προαιρετικά)
 * για μια συγκεκριμένη υπηρεσία.
 * Τα δεδομένα αποθηκεύονται στη βάση Firebase Firestore.
 */
class MakeAppointment: AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var providerSpinner: Spinner
    private lateinit var dateSpinner: Spinner
    private lateinit var timeSpinner: Spinner
    private lateinit var notesEt: EditText
    private lateinit var saveBtn: Button
    private lateinit var serviceNameTv: TextView

    private var providersList = listOf<Provider>()
    private var cost: Double = 0.0
    private var serviceId = ""
    private var serviceNameKey = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_make_appointment)

        val backBtn: Button = findViewById(R.id.backBtn)
        backBtn.setOnClickListener {
            finish() // κλείνει την τρέχουσα activity και επιστρέφει
        }

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        serviceNameTv = findViewById(R.id.serviceNameTv)
        providerSpinner = findViewById(R.id.providerSpinner)
        dateSpinner = findViewById(R.id.dateSpinner)
        timeSpinner = findViewById(R.id.timeSpinner)
        notesEt = findViewById(R.id.notesEt)
        saveBtn = findViewById(R.id.saveAppointmentBtn)
        cost =  intent.getDoubleExtra("cost", 0.0)
        serviceId = intent.getStringExtra("serviceId") ?: ""
        serviceNameKey = intent.getStringExtra("serviceName") ?: ""
        serviceNameTv.text = getLocalizedString(serviceNameKey)

        loadProviders(serviceId)

        saveBtn.setOnClickListener {
            saveAppointment()
        }
    }

    private fun loadProviders(serviceId: String) {
        db.collection("providers")
            .whereEqualTo("serviceId", serviceId)
            .get()
            .addOnSuccessListener { result ->
                Log.d("FIRESTORE", "Providers found: ${result.size()}")

                val providerKeys = mutableListOf<String>()
                val providerNames = mutableListOf<String>()

                providersList = result.map { doc ->
                    val p = doc.toObject(Provider::class.java)

                    // Κρατάμε το key για αποθήκευση
                    providerKeys.add(p.nameKey)

                    // Κρατάμε το localized όνομα για εμφάνιση
                    providerNames.add(getLocalizedString(p.nameKey))

                    p
                }

                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    providerNames
                )

                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                providerSpinner.adapter = adapter

                providerSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long
                    ) {
                        val selectedProvider = providersList[position]
                        updateDaySpinner(selectedProvider)
                    }

                    override fun onNothingSelected(parent: AdapterView<*>) {}
                }
            } .addOnFailureListener {
                Log.e("FIRESTORE", "Error loading providers", it)
            }
    }

    private fun updateDaySpinner(provider: Provider) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, provider.availableDays)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dateSpinner.adapter = adapter

        dateSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long
            ) {
                val selectedDay = provider.availableDays[position]
                updateTimeSpinner(provider, selectedDay)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun updateTimeSpinner(provider: Provider, selectedDay: String) {
        // Για απλότητα, υποθέτουμε ότι οι availableHours ισχύουν για όλες τις μέρες
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, provider.availableHours)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        timeSpinner.adapter = adapter
    }

    /**
     * Τα βασικά χαρακτηριστικά της υπηρεσίας (κατηγορία, διάρκεια, κόστος)
     * αποθηκεύονται ως στιγμιότυπο (snapshot) στο ραντεβού,
     * ώστε να διευκολύνεται η προβολή ιστορικού.
     */
    private fun saveAppointment() {
        val providerNameKey = providerSpinner.selectedItem.toString()
        val day = dateSpinner.selectedItem.toString()
        val time = timeSpinner.selectedItem.toString()
        val notes = notesEt.text.toString()
        val cost = intent.getDoubleExtra("cost", 0.0)
        val category = intent.getStringExtra("category") ?: ""
        val duration = intent.getIntExtra("duration", 0)

        val userId = auth.currentUser?.uid ?: return
        // Δημιουργούμε νέο έγγραφο για να πάρει μοναδικό appointmentId
        val docRef = db.collection("appointments").document()

        val appointment = hashMapOf(
            "appointmentId" to docRef.id,
            "serviceId" to serviceId,
            "serviceNameKey" to serviceNameKey,
            "providerNameKey" to providerNameKey,
            "date" to day,
            "time" to time,
            "cost" to cost,
            "category" to category,
            "duration" to duration,
            "notes" to notes,
            "userId" to userId
        )

        db.collection("appointments").add(appointment)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.appointment_saved), Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, getString(R.string.appointment_save_error), Toast.LENGTH_LONG).show()
            }
    }
}