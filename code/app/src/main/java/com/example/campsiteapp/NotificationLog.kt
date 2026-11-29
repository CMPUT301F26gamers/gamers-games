package com.example.campsiteapp


enum class NotificationMethod {
    IN_APP,
    EMAIL
}

enum class NotificationType {
    MESSAGE,
    DELETION,
    EVENT_UPDATE
}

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