package com.example.campsiteapp

import androidx.lifecycle.ViewModel

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Provides notification search results from the notification repository.
 */
class NotificationViewModel : ViewModel() {

    private val repository = NotificationRepository()

    /**
     * Searches notification titles and sender or recipient names without regard to case.
     *
     * @param searchText Text to search for; an empty string matches all notifications
     * @return Matching locally loaded notification logs
     */
    fun getNotifications(searchText: String): List<NotificationLog> {
        return repository.notifications.filter {
            it.title.contains(searchText, ignoreCase = true)
                    || it.senderName.contains(searchText, ignoreCase = true)
                    || it.recipientName.contains(searchText, ignoreCase = true)
        }
    }
}