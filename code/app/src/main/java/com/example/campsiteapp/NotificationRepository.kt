package com.example.campsiteapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class NotificationRepository {
    private val db = Firebase.firestore

    private val notificationsRef = db.collection("notifications")

    private val _notifications = mutableStateListOf<NotificationLog>()

    init {
        notificationsRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }

            _notifications.clear()

            snapshot?.documents?.forEach { document ->
                val notification = document.toObject(NotificationLog::class.java)
                if (notification != null) {
                    _notifications.add(notification)
                }
            }
        }
    }

    fun addNotification(notification: NotificationLog) {
        notificationsRef.document(notification.id).set(notification)
    }

    fun getNotification(notificationId: String): NotificationLog? {

        return _notifications.find {
            it.id == notificationId
        }
    }

    val notifications: List<NotificationLog>
        get() = _notifications

    fun getNotificationsForUser(
        userId: String
    ): List<NotificationLog> {
        //var userNotifications: List<NotificationLog>
        //notificationsRef
            //.whereEqualTo("recipientId", userId)
        return notifications.filter {
            it.recipientId == userId
        }
    }
}