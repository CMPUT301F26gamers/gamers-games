package com.example.campsiteapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

/**
 * Repository responsible for storing and retrieving notifications from Firestore.
 *
 * Notifications are synchronized with the "notifications" collection using a
 * snapshot listener, allowing the local notification list to stay up to date
 * with changes made by any user of the application.
 */
class NotificationRepository {
    private val db = Firebase.firestore

    private val notificationsRef = db.collection("notifications")

    /**
     * Local cache of notifications synchronized from Firestore.
     */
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
     * Adds a notification to Firestore.
     *
     * If a notification with the same ID already exists, it will be overwritten.
     *
     * @param notification The notification to store.
     */
    fun addNotification(notification: NotificationLog) {
        notificationsRef.document(notification.id).set(notification)
    }

    /**
     * Retrieves a notification by its unique identifier.
     *
     * @param notificationId The ID of the notification to search for.
     * @return The matching notification, or null if no notification exists
     * with the supplied ID.
     */
    fun getNotification(notificationId: String): NotificationLog? {

        return _notifications.find {
            it.id == notificationId
        }
    }

    /**
     * All notifications currently loaded from Firestore.
     *
     * The returned list is automatically updated when Firestore changes.
     */
    val notifications: List<NotificationLog>
        get() = _notifications

    /**
     * Returns all notifications addressed to a specific user.
     *
     * This is primarily used by the user notifications screen to display
     * only notifications intended for the currently signed-in user.
     *
     * @param userId The recipient's unique user ID.
     * @return A list containing all notifications whose recipient ID matches
     * the supplied user ID.
     */
    fun getNotificationsForUser(
        userId: String
    ): List<NotificationLog> {
        return notifications.filter {
            it.recipientId == userId
        }
    }
}