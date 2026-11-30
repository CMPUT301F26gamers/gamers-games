package com.example.campsiteapp

import java.util.UUID

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Creates notification logs with unique IDs and saves them through the repository.
 *
 * @property notificationRepository Repository used to store each notification
 */
class NotificationService(
    private val notificationRepository: NotificationRepository
) {

    /**
     * Creates and saves a notification log with the current timestamp.
     * The delivery method is recorded in the log; this method does not send an email or system notification.
     *
     * @param senderId The sender's ID
     * @param senderName The sender's display name
     * @param recipientId The recipient's ID
     * @param recipientName The recipient's display name, if available
     * @param title The notification title
     * @param message The notification body
     * @param type The notification category
     * @param method The delivery method recorded in the log
     */
    fun sendNotification(
        senderId: String,
        senderName: String,
        recipientId: String,
        recipientName: String = "",
        title: String,
        message: String,
        type: NotificationType,
        method: NotificationMethod = NotificationMethod.IN_APP
    ) {
        val profile = AppUser.profile


        val notification = NotificationLog(
            id = UUID.randomUUID().toString(),
            senderId = senderId,
            recipientId = recipientId,
            senderName = senderName,
            recipientName = recipientName,
            method = method,
            type = type,
            title = title,
            message = message,
            timestamp = System.currentTimeMillis()
        )

        notificationRepository.addNotification(notification)
    }
}