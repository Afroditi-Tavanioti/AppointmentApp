package com.example.appointmentapp
import java.io.Serializable

data class User(
    val firstName: String = "",
    val lastName: String = "",
    val birthDate: String = "",
    val phone: String = "",
    val email: String = ""

): Serializable
