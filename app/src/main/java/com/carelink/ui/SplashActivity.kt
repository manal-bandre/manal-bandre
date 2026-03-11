package com.carelink.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.repository.FirebaseRepository

class SplashActivity : AppCompatActivity() {
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.carelink.R.layout.activity_splash)
        val user = repo.auth.currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        repo.fetchRole(user.uid) { role ->
            val target = when (role?.name) {
                "PATIENT" -> PatientDashboardActivity::class.java
                "DOCTOR" -> DoctorDashboardActivity::class.java
                "GUARDIAN" -> GuardianMonitoringActivity::class.java
                "ADMIN" -> AdminPanelActivity::class.java
                else -> LoginActivity::class.java
            }
            startActivity(Intent(this, target))
            finish()
        }
    }
}
