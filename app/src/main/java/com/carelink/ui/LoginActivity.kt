package com.carelink.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.model.UserRole
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            repo.login(binding.etEmail.text.toString(), binding.etPassword.text.toString()) { success, error ->
                if (!success) {
                    Toast.makeText(this, error ?: "Login failed", Toast.LENGTH_SHORT).show()
                } else {
                    val uid = repo.auth.currentUser?.uid
                    if (uid == null) {
                        Toast.makeText(this, "User session not found", Toast.LENGTH_SHORT).show()
                    }
                    repo.fetchRole(uid) { role ->
                        val target = when (role ?: UserRole.PATIENT) {
                            UserRole.PATIENT -> PatientDashboardActivity::class.java
                            UserRole.DOCTOR -> DoctorDashboardActivity::class.java
                            UserRole.GUARDIAN -> GuardianMonitoringActivity::class.java
                            UserRole.ADMIN -> AdminPanelActivity::class.java
                        }
                        startActivity(Intent(this, target))
                        finish()
                    }
                }
            }
        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }
}
