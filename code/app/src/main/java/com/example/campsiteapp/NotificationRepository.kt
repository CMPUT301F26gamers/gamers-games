package com.example.campsiteapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Saves notification logs in Firestore and listens for updates.
 * The local state list supplies notifications to the app's screens.
 */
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

    /**
     * Saves a notification log using its ID as the Firestore document ID.
     *
     * @param notification The notification to store
     */
    fun addNotification(notification: NotificationLog) {
        notificationsRef.document(notification.id).set(notification)
    }

    /**
     * Finds a notification in the local list.
     *
     * @param notificationId The notification ID
     * @return The matching notification, or null if it is not loaded
     */
    fun getNotification(notificationId: String): NotificationLog? {

        return _notifications.find {
            it.id == notificationId
        }
    }

    /**
     * Gets all locally loaded notification logs.
     */
    val notifications: List<NotificationLog>
        get() = _notifications

    /**
     * Gets locally loaded notifications addressed to a user.
     *
     * @param userId The recipient's user ID
     * @return Notifications for that recipient
     */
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