package com.carelink.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.carelink.databinding.ActivityQrScannerBinding
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class QRScannerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQrScannerBinding

    private val scannerLauncher = registerForActivityResult(ScanContract()) { result ->
        binding.tvScanResult.text = result.contents ?: "No result"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrScannerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartScan.setOnClickListener {
            val options = ScanOptions().setPrompt("Scan patient QR").setBeepEnabled(true)
            scannerLauncher.launch(options)
        }

        binding.btnFetchHistory.setOnClickListener {
            Toast.makeText(this, "Fetch medical history for scanned patient ID", Toast.LENGTH_SHORT).show()
        }
    }
}
