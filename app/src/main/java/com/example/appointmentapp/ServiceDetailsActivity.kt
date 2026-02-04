package com.example.appointmentapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ServiceDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_service_details)

        val backBtn: Button = findViewById(R.id.backBtn)
        backBtn.setOnClickListener {
            finish() // κλείνει την τρέχουσα activity και επιστρέφει στον κατάλογο
        }

        val service = intent.getSerializableExtra("service") as Service

        val serviceNameText = findViewById<TextView>(R.id.tvServiceName)
        val categoryText = findViewById<TextView>(R.id.tvServiceCategory)
        val shortDescText = findViewById<TextView>(R.id.tvServiceShortDesc)
        val fullDescText = findViewById<TextView>(R.id.tvFullDesc)
        val durationText = findViewById<TextView>(R.id.tvDuration)
        val minMaxText = findViewById<TextView>(R.id.tvMinMaxDuration)
        val priceText = findViewById<TextView>(R.id.tvPrice)


        serviceNameText.text = getLocalizedString(service.nameKey)
        categoryText.text = getLocalizedString(service.categoryKey)
        shortDescText.text = getLocalizedString(service.shortDescriptionKey)
        fullDescText.text = getLocalizedString(service.fullDescriptionKey)

        durationText.text =
            getString(R.string.service_duration, service.durationMinutes)

        minMaxText.text =
            getString(R.string.service_min_max_duration, service.minDuration, service.maxDuration)

        priceText.text =
            getString(R.string.service_price, service.price)

        val bookBtn: Button = findViewById(R.id.bookAppointmentBtn)
        bookBtn.setOnClickListener {
            val intent = Intent(this, MakeAppointment::class.java)
            intent.putExtra("serviceId", service.serviceId) // ή ένα μοναδικό id από Firestore
            intent.putExtra("serviceName", service.nameKey)
            intent.putExtra("cost", service.price)
            startActivity(intent)
        }
    }
}