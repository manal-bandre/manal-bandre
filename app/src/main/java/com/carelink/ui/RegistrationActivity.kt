package com.carelink.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.carelink.data.model.UserRole
import com.carelink.data.repository.FirebaseRepository
import com.carelink.databinding.ActivityRegistrationBinding

class RegistrationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegistrationBinding
    private val repo = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.roleSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, UserRole.entries.map { it.name })
        binding.btnCreateAccount.setOnClickListener {
            val role = UserRole.valueOf(binding.roleSpinner.selectedItem.toString())
            repo.registerUser(
                binding.etEmail.text.toString(),
                binding.etPassword.text.toString(),
                role,
                binding.etName.text.toString()
            ) { success, error ->
                Toast.makeText(this, if (success) "Registration complete" else (error ?: "Error"), Toast.LENGTH_SHORT).show()
                if (success) finish()
            }
        }
    }
}
