package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Screen where an owner reviews the notifications they have sent.
 * Groups matching messages sent within the same minute and shows their recipients when selected.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.text.DateFormat
import java.util.Date

/**
 * A group of matching notification logs shown as one sent message.
 *
 * @property title The shared notification title
 * @property message The shared message body
 * @property timestamp The latest timestamp in the group, in milliseconds
 * @property recipientIds Recipient IDs collected from the grouped logs
 */
data class SentNotification(
    val title: String,
    val message: String,
    val timestamp: Long,
    val recipientIds: List<String>
)

/**
 * Groups notifications with the same title and body within the same minute.
 * The caller supplies the logs for the sender being displayed.
 *
 * @param notifications The notification logs to group
 * @return Grouped messages ordered by their latest timestamp, newest first
 */
fun groupSentNotifications(notifications: List<NotificationLog>): List<SentNotification> =
    notifications.groupBy { Triple(it.title, it.message, it.timestamp / 60_000) }
        .values
        .map { logs ->
            SentNotification(
                title = logs.first().title,
                message = logs.first().message,
                timestamp = logs.maxOf { it.timestamp },
                recipientIds = logs.map { it.recipientId }
            )
        }
        .sortedByDescending { it.timestamp }

@Composable
fun SentNotificationsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    notifications: List<NotificationLog>,
    names: Map<String, String>
) {
    var selected by remember { mutableStateOf<SentNotification?>(null) }
    val sent = groupSentNotifications(notifications)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        ScreenHeader(title = "Sent Notifications", onBack = { navController.popBackStack() })

        if (sent.isEmpty()) {
            Text(
                text = "No notifications sent yet",
                color = Color.White,
                modifier = Modifier
                    .padding(16.dp)
                    .testTag("noSentNotifications")
            )
        }

        LazyColumn {
            items(sent) { notification ->
                SentNotificationRow(
                    notification = notification,
                    onClick = { selected = notification }
                )
            }
        }
    }

    selected?.let { notification ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(notification.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(notification.message)
                    Text("Recipients:", fontWeight = FontWeight.Bold)
                    notification.recipientIds.forEach { id ->
                        Text(names[id]?.ifBlank { null } ?: id)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selected = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun SentNotificationRow(
    notification: SentNotification,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(Color.LightGray, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(
            text = notification.title,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = "Recipients: " + notification.recipientIds.size,
            color = Color.DarkGray
        )

        Text(
            text = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(notification.timestamp)),
            color = Color.DarkGray
        )
    }
}