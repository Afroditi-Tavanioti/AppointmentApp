package com.example.appointmentapp

data class Provider(
    var providerId: String = "",
    var nameKey: String = "",
    var serviceId: String = "",
    var availableDays: List<String> = emptyList(),
    var availableHours: List<String> = emptyList()
) : java.io.Serializable

