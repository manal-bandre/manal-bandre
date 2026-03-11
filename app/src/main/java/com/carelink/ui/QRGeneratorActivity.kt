package com.carelink.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityQrGeneratorBinding
import com.carelink.utils.QRUtils

class QRGeneratorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQrGeneratorBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrGeneratorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val patientId = repo.auth.currentUser?.uid ?: "UNKNOWN"
        binding.ivQr.setImageBitmap(QRUtils.generateQr(patientId))
        binding.tvPatientId.text = patientId
    }
}
