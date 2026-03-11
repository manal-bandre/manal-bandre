package com.carelink.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityAdminPanelBinding
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class AdminPanelActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminPanelBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminPanelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnVerifyDoctor.setOnClickListener {
            val doctorId = binding.etDoctorId.text.toString()
            repo.verifyDoctor(doctorId, true) { ok ->
                binding.tvAdminLog.text = if (ok) "Doctor verified: $doctorId" else "Verification failed"
            }
        }

        binding.btnLoadSystemActivity.setOnClickListener {
            Firebase.firestore.collection("users").get().addOnSuccessListener { users ->
                val reportCountTask = Firebase.firestore.collectionGroup("reports").get()
                reportCountTask.addOnSuccessListener { reports ->
                    binding.tvAdminLog.text = "Users: ${users.size()}\nReports: ${reports.size()}"
                }.addOnFailureListener {
                    binding.tvAdminLog.text = "Users: ${users.size()}\nReports: unavailable"
                }
            }
        }

        binding.tvAdminConfigHint.text = "Admin access is role-based via Firestore users/{uid}.role = ADMIN"
    }
}
