package com.example.campsiteapp

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import org.junit.Rule
import org.junit.Test

class SentNotificationsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun showScreen(notifications: List<NotificationLog>) {
        composeTestRule.setContent {
            SentNotificationsScreen(
                navController = rememberNavController(),
                notifications = notifications,
                names = mapOf("u1" to "Alex P.", "u2" to "Jane D.")
            )
        }
    }

    private val sent = listOf(
        NotificationLog(id = "1", senderId = "owner1", recipientId = "u1", title = "Lottery Result", message = "You won Lakeside", timestamp = 1_000_000),
        NotificationLog(id = "2", senderId = "owner1", recipientId = "u2", title = "Lottery Result", message = "You won Lakeside", timestamp = 1_000_010)
    )

    @Test
    fun testEmptyMessageWhenNothingSent() {
        showScreen(emptyList())
        composeTestRule.onNodeWithTag("noSentNotifications").assertExists()
    }

    @Test
    fun testSentNotificationShowsRecipientCount() {
        showScreen(sent)
        composeTestRule.onNodeWithTag("noSentNotifications").assertDoesNotExist()
        composeTestRule.onNodeWithText("Lottery Result").assertExists()
        composeTestRule.onNodeWithText("Recipients: 2").assertExists()
    }

    @Test
    fun testClickingShowsMessageAndRecipients() {
        showScreen(sent)
        composeTestRule.onNodeWithText("Recipients: 2").performClick()
        composeTestRule.onNodeWithText("You won Lakeside").assertExists()
        composeTestRule.onNodeWithText("Alex P.").assertExists()
        composeTestRule.onNodeWithText("Jane D.").assertExists()
        composeTestRule.onNodeWithText("Close").performClick()
        composeTestRule.onNodeWithText("You won Lakeside").assertDoesNotExist()
    }
}
