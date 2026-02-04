package com.example.appointmentapp
import java.io.Serializable
/**
 * Model κλάση που αναπαριστά ένα ραντεβού.
 * Χρησιμοποιείται για το mapping δεδομένων από τη Firestore
 * σε αντικείμενα Kotlin.
 */
data class Appointment(
    val appointmentId: String = "",
    val userId: String = "",
    val serviceId: String = "",
    val serviceNameKey: String = "",
    val providerNameKey: String = "",
    val date: String = "",
    val time: String = "",
    val duration: Int = 0,
    val cost: Double = 0.0,
    val notes: String = "",
    val status: String = "active"
): Serializable
