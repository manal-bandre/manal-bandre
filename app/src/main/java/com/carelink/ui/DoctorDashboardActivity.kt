package com.carelink.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.model.Medication
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityDoctorDashboardBinding

class DoctorDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDoctorDashboardBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnScanQr.setOnClickListener { startActivity(Intent(this, QRScannerActivity::class.java)) }

        binding.btnAddPrescription.setOnClickListener {
            val patientId = binding.etPatientId.text.toString()
            val med = Medication(
                patientID = patientId,
                medicineName = binding.etMedicine.text.toString(),
                dosage = binding.etDosage.text.toString(),
                scheduleTime = System.currentTimeMillis() + 3_600_000
            )
            repo.addMedication(med) { success ->
                Toast.makeText(this, if (success) "Prescription added" else "Failed", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnUploadDiagnosis.setOnClickListener {
            startActivity(Intent(this, UploadReportActivity::class.java))
        }
    }
}
