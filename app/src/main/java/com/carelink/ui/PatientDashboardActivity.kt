package com.carelink.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.model.Medication
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityPatientDashboardBinding
import com.carelink.notifications.MedicineAlarmReceiver

class PatientDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPatientDashboardBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPatientDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGenerateQr.setOnClickListener { startActivity(Intent(this, QRGeneratorActivity::class.java)) }
        binding.btnUploadReport.setOnClickListener { startActivity(Intent(this, UploadReportActivity::class.java)) }
        binding.btnPrescriptionHistory.setOnClickListener { startActivity(Intent(this, PrescriptionHistoryActivity::class.java)) }
        binding.btnReminders.setOnClickListener { startActivity(Intent(this, MedicineReminderActivity::class.java)) }

        binding.btnAddReminder.setOnClickListener {
            val medicine = binding.etMedicineName.text.toString()
            val dose = binding.etDosage.text.toString()
            val triggerAt = System.currentTimeMillis() + 60_000
            val uid = repo.auth.currentUser?.uid ?: return@setOnClickListener
            val medication = Medication(patientID = uid, medicineName = medicine, dosage = dose, scheduleTime = triggerAt)
            repo.addMedication(medication) { added ->
                if (added) {
                    scheduleAlarm(medicine, triggerAt)
                    Toast.makeText(this, "Reminder scheduled", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun scheduleAlarm(medicineName: String, triggerAtMillis: Long) {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, MedicineAlarmReceiver::class.java).putExtra("medicineName", medicineName)
        val pendingIntent = PendingIntent.getBroadcast(this, medicineName.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }
}
