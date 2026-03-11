package com.carelink.data.model

data class Medication(
    val medicationID: String = "",
    val patientID: String = "",
    val medicineName: String = "",
    val dosage: String = "",
    val scheduleTime: Long = 0L,
    val takenStatus: Boolean = false
)
