package com.carelink.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class CareLinkMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        NotificationHelper.show(
            this,
            message.notification?.title ?: "CareLink Alert",
            message.notification?.body ?: "You have a new healthcare update"
        )
    }
}
