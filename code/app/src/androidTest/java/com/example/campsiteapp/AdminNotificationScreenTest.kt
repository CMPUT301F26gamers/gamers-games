package com.example.campsiteapp

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdminNotificationScreenTest() {
    @get:Rule
    val composeTestRule = createComposeRule()

    val testNotifications = listOf(
        NotificationLog("1","1","2","Joe","Bob", title = "Hello", message = "Nice to Meet You"),
        NotificationLog("2","7","9","Trevor","M",title = "Bye",message="Goodbye")
    )

    @Before
    fun setUp() {
        composeTestRule.setContent {
            AdminNotificationsScreen(
                navController = rememberNavController(),
                notifications = testNotifications
            )
        }
    }

    @Test
    fun testNotificationsShow() {
        composeTestRule.onNodeWithText("Hello").assertExists()
        composeTestRule.onNodeWithText("Bye").assertExists()
    }

    @Test
    fun testSearchFilters() {
        composeTestRule.onNodeWithTag("searchTitle").performTextInput("Hello")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Bye").assertDoesNotExist()

        composeTestRule.onNodeWithTag("filterButton").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("searchSender").performTextInput("Joe")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notificationTitle_1").assertExists()

        composeTestRule.onNodeWithTag("searchRecipient").performTextInput("Lily")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notificationTitle_1").assertDoesNotExist()
    }
}