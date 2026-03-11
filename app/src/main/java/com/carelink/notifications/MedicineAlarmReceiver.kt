package com.carelink.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MedicineAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineName = intent.getStringExtra("medicineName") ?: "Medicine"
        NotificationHelper.show(context, "Time to take medicine", "Please confirm $medicineName as taken.")
    }
}
