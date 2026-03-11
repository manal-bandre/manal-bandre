package com.carelink.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityGuardianMonitoringBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class GuardianMonitoringActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGuardianMonitoringBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuardianMonitoringBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uid = repo.auth.currentUser?.uid ?: return
        repo.saveGuardianToken(uid)

        binding.btnLinkPatient.setOnClickListener {
            val patientId = binding.etPatientId.text.toString()
            Firebase.firestore.collection("patients").document(patientId).update("guardianID", uid)
            binding.tvStatus.text = "Linked to patient: $patientId"
        }

        binding.btnLoadAdherence.setOnClickListener {
            val patientId = binding.etPatientId.text.toString()
            Firebase.firestore.collection("medications").whereEqualTo("patientID", patientId).get().addOnSuccessListener { query ->
                val adherence = query.documents.joinToString("\n") {
                    "${it.getString("medicineName")} -> taken: ${it.getBoolean("takenStatus")}"
                }
                binding.tvStatus.text = adherence.ifBlank { "No medication records" }
            }
        }
    }
}
