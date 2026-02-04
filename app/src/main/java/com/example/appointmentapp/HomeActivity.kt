package com.example.appointmentapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.widget.Button
import android.widget.ListView
import android.widget.ArrayAdapter
import com.google.firebase.auth.FirebaseAuth
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.AdapterView
import android.widget.Spinner
import android.view.View
class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var logoutBtn: Button
    //private lateinit var appointmentListView: ListView

    private lateinit var recyclerView: RecyclerView
    private lateinit var serviceAdapter: ServiceAdapter
    //private val serviceList = mutableListOf<Service>()
    private val allServices = mutableListOf<Service>()  // Όλες οι υπηρεσίες
    private val serviceList = mutableListOf<Service>() // Αυτή η λίστα πηγαίνει στον adapter
    private val db = FirebaseFirestore.getInstance()
    private lateinit var categorySpinner: Spinner


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Firebase auth instance
        auth = FirebaseAuth.getInstance()
        // Views
        logoutBtn = findViewById(R.id.logoutBtn)
        recyclerView = findViewById(R.id.appointmentListView)
        categorySpinner = findViewById(R.id.categorySpinner)
        recyclerView.layoutManager = LinearLayoutManager(this)


        serviceAdapter = ServiceAdapter(serviceList) { service ->
            // Όταν γίνεται κλικ σε υπηρεσία → Λεπτομέρειες
            val intent = Intent(this, ServiceDetailsActivity::class.java)
            intent.putExtra("service", service)
            startActivity(intent)
        }
        recyclerView.adapter = serviceAdapter

        setupSpinner()

        loadServices()

        // Logout button
        logoutBtn.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Δεν θέλουμε να επιστρέψει εδώ με το back button
        }

        val myAppointmentsBtn: Button = findViewById(R.id.myAppointmentsBtn)
        myAppointmentsBtn.setOnClickListener {
            val intent = Intent(this, AppointmentsActivity::class.java)
            startActivity(intent)
        }

        val profileBtn: Button = findViewById(R.id.profileBtn)
        profileBtn.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupSpinner() {
        val categories = listOf( getString(R.string.cat_all),
            getString(R.string.cat_health),
            getString(R.string.cat_wellness),
            getString(R.string.cat_education)
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                filterServices(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Αν δεν επιλέξει τίποτα, εμφανίζουμε όλες τις υπηρεσίες
                filterServices(0)
            }
        }
    }
    private fun filterServices(position: Int) {
        //filteredList.clear()
        val filteredList = when (position) {
        0 -> allServices // Όλες
        1 -> allServices.filter { it.categoryKey == "category_health" }
        2 -> allServices.filter { it.categoryKey == "category_wellness" }
        3 -> allServices.filter { it.categoryKey == "category_education" }
        else -> allServices
        }
        serviceAdapter.updateList(filteredList)
    }
    private fun loadServices() {
        db.collection("services")
            .get()
            .addOnSuccessListener { result ->
                allServices.clear()
                for (doc in result) {
                   // val service = doc.toObject(Service::class.java)
                    val service = doc.toObject(Service::class.java).copy(serviceId = doc.id)
                    allServices.add(service)
                }
                //serviceAdapter.notifyDataSetChanged()
                filterServices(0)
            }
            .addOnFailureListener {
                // handle errors
            }
    }
}
