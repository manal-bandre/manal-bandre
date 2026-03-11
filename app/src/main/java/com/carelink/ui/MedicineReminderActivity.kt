package com.carelink.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityMedicineReminderBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MedicineReminderActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMedicineReminderBinding
    private val repo = FirebaseRepository()
    private var latestMedicationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicineReminderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uid = repo.auth.currentUser?.uid ?: return
        Firebase.firestore.collection("medications")
            .whereEqualTo("patientID", uid)
            .whereEqualTo("takenStatus", false)
            .addSnapshotListener { snap, _ ->
                val first = snap?.documents?.firstOrNull()
                latestMedicationId = first?.id
                binding.tvPendingMedication.text = first?.getString("medicineName") ?: "No pending medicine"
            }

        binding.btnMarkTaken.setOnClickListener {
            val id = latestMedicationId ?: return@setOnClickListener
            repo.updateMedicationTaken(id, true) { success ->
                Toast.makeText(this, if (success) "Marked as taken" else "Failed", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvMissedInfo.text = "If not confirmed in 15 minutes, guardian alert should be sent via Cloud Function/FCM workflow."
    }
}
