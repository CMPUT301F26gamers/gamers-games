package com.example.campsiteapp

import org.junit.Assert.assertEquals
import org.junit.Test

class SentNotificationsTest {

    private fun log(id: String, recipient: String, title: String, message: String, time: Long) =
        NotificationLog(id = id, senderId = "owner1", recipientId = recipient, title = title, message = message, timestamp = time)

    @Test
    fun oneSendToManyRecipientsIsGroupedTogether() {
        val sent = groupSentNotifications(
            listOf(
                log("1", "u1", "Lottery Result", "You won", 1_000_000),
                log("2", "u2", "Lottery Result", "You won", 1_000_050)
            )
        )
        assertEquals(1, sent.size)
        assertEquals(listOf("u1", "u2"), sent.first().recipientIds)
    }

    @Test
    fun differentMessagesStaySeparateAndNewestComesFirst() {
        val sent = groupSentNotifications(
            listOf(
                log("1", "u1", "Lottery Result", "You won", 1_000_000),
                log("2", "u2", "Lottery Result", "You lost", 1_000_000),
                log("3", "u3", "Reminder", "Check in soon", 9_000_000)
            )
        )
        assertEquals(3, sent.size)
        assertEquals("Reminder", sent.first().title)
    }

    @Test
    fun noLogsMeansNothingSent() {
        assertEquals(0, groupSentNotifications(emptyList()).size)
    }
}
