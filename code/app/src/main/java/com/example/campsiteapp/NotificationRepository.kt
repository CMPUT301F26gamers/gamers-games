package com.example.campsiteapp

import androidx.compose.runtime.mutableStateListOf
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

}