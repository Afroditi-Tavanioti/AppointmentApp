package com.example.appointmentapp

data class Service (
    val nameKey: String = "",
    val categoryKey: String = "",
    val shortDescriptionKey: String = "",
    val fullDescriptionKey: String = "",
    val durationMinutes: Int = 0,
    val minDuration: Int = 0,
    val maxDuration: Int = 0,
    val price: Double = 0.0,
    var serviceId: String = ""

): java.io.Serializable

