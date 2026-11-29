package com.example.campsiteapp

import java.util.UUID

class NotificationService(
    private val notificationRepository: NotificationRepository
) {

    fun sendNotification(
        senderId: String,
        senderName: String,
        recipientId: String,
        recipientName: String,
        title: String,
        message: String,
        type: NotificationType,
        method: NotificationMethod = NotificationMethod.IN_APP
    ) {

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

        // Later:
        // NotificationHelper.showNotification(...)
        // Email sending logic
    }
}