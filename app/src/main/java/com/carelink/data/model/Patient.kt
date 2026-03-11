package com.carelink.data.model

data class Patient(
    val patientID: String = "",
    val name: String = "",
    val age: Int = 0,
    val guardianID: String = "",
    val medicalHistory: String = ""
)
