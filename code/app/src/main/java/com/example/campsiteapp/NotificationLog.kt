package com.example.campsiteapp


// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Delivery methods recorded on a notification log.
 */
enum class NotificationMethod {
    IN_APP,
    EMAIL
}

/**
 * Categories used to describe the purpose of a notification.
 */
enum class NotificationType {
    MESSAGE,
    DELETION,
    EVENT_UPDATE
}

/**
 * Campsite class that holds information about each Notification.
 *
 * Stores specific information such as the id, senderID, recipientID, senderName, recipientName,
 * method, type, title, message and timestamp
 *
 * @property id The unique identifier for the Notification
 * @property senderId The ID of the sender
 * @property recipientId The ID of the recipient
 * @property senderName The name of the sender
 * @property recipientName The name of the recipient
 * @property method The method by which the notification was sent
 * @property type The type of notification
 * @property title The title of the notification
 * @property message The message of the notification
 * @property timestamp The timestamp that the notification was sent at
 */
data class NotificationLog (
    val id: String = "",
    val senderId: String = "",
    val recipientId: String = "",
    val senderName: String = "",
    val recipientName: String = "",
    val method: NotificationMethod = NotificationMethod.IN_APP,
    val type: NotificationType = NotificationType.MESSAGE,
    val title: String = "",
    val message: String = "",
    val timestamp: Long = 0L
) {
}