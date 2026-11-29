package com.example.campsiteapp

import androidx.lifecycle.ViewModel

class NotificationViewModel : ViewModel() {

    private val repository = NotificationRepository()

    fun getNotifications(searchText: String): List<NotificationLog> {
        return repository.notifications.filter {
            it.title.contains(searchText, ignoreCase = true)
                    || it.senderName.contains(searchText, ignoreCase = true)
                    || it.recipientName.contains(searchText, ignoreCase = true)
        }
    }
}