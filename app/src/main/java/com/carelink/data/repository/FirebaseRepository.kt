package com.carelink.data.repository

import com.carelink.data.model.Doctor
import com.carelink.data.model.Guardian
import com.carelink.data.model.Medication
import com.carelink.data.model.Patient
import com.carelink.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage

class FirebaseRepository {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()

    fun registerUser(
        email: String,
        password: String,
        role: UserRole,
        name: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: return@addOnSuccessListener
                val rolePayload = mapOf("uid" to uid, "role" to role.name)
                db.collection("users").document(uid).set(rolePayload)
                when (role) {
                    UserRole.PATIENT -> db.collection("patients").document(uid).set(Patient(uid, name, 0, "", ""))
                    UserRole.DOCTOR -> db.collection("doctors").document(uid).set(Doctor(uid, name, "General", false))
                    UserRole.GUARDIAN -> db.collection("guardians").document(uid).set(Guardian(uid, name, "", ""))
                    UserRole.ADMIN -> db.collection("admins").document(uid).set(mapOf("uid" to uid, "name" to name))
                }
                onResult(true, null)
            }
            .addOnFailureListener { onResult(false, it.localizedMessage) }
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { onResult(false, it.localizedMessage) }
    }

    fun fetchRole(uid: String, onRoleLoaded: (UserRole?) -> Unit) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { snap ->
                val roleName = snap.getString("role")
                onRoleLoaded(roleName?.let { UserRole.valueOf(it) })
            }
            .addOnFailureListener { onRoleLoaded(null) }
    }

    fun uploadReport(uid: String, fileName: String, bytes: ByteArray, onResult: (Boolean, String?) -> Unit) {
        val ref = storage.reference.child("reports/$uid/$fileName")
        ref.putBytes(bytes)
            .addOnSuccessListener { ref.downloadUrl.addOnSuccessListener { onResult(true, it.toString()) } }
            .addOnFailureListener { onResult(false, it.localizedMessage) }
    }

    fun addMedication(medication: Medication, onResult: (Boolean) -> Unit) {
        val id = if (medication.medicationID.isBlank()) db.collection("medications").document().id else medication.medicationID
        db.collection("medications").document(id)
            .set(medication.copy(medicationID = id))
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun updateMedicationTaken(medicationID: String, taken: Boolean, onResult: (Boolean) -> Unit) {
        db.collection("medications").document(medicationID)
            .update("takenStatus", taken)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun saveGuardianToken(uid: String) {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            db.collection("guardians").document(uid).update("notificationToken", token)
        }
    }

    fun verifyDoctor(doctorID: String, verified: Boolean, onResult: (Boolean) -> Unit) {
        db.collection("doctors").document(doctorID)
            .update("verified", verified)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
