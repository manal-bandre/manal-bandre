package com.carelink.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityUploadReportBinding

class UploadReportActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUploadReportBinding
    private val repo = FirebaseRepository()
    private var selectedUri: Uri? = null

    private val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedUri = uri
        binding.tvSelectedFile.text = uri?.lastPathSegment ?: "No file selected"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUploadReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPickFile.setOnClickListener { picker.launch("*/*") }

        binding.btnUpload.setOnClickListener {
            val uri = selectedUri ?: return@setOnClickListener
            val bytes = contentResolver.openInputStream(uri)?.readBytes() ?: return@setOnClickListener
            val uid = repo.auth.currentUser?.uid ?: return@setOnClickListener
            repo.uploadReport(uid, "report_${System.currentTimeMillis()}", bytes) { success, url ->
                Toast.makeText(this, if (success) "Uploaded: $url" else "Upload failed", Toast.LENGTH_LONG).show()
            }
        }
    }
}
