package com.carelink.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityPrescriptionHistoryBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class PrescriptionHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPrescriptionHistoryBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrescriptionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uid = repo.auth.currentUser?.uid ?: return
        Firebase.firestore.collection("medications")
            .whereEqualTo("patientID", uid)
            .addSnapshotListener { value, _ ->
                val history = value?.documents?.joinToString("\n") {
                    "• ${it.getString("medicineName")} ${it.getString("dosage")} Taken:${it.getBoolean("takenStatus")}"
                } ?: "No prescriptions"
                binding.tvHistory.text = history
            }
    }
}
