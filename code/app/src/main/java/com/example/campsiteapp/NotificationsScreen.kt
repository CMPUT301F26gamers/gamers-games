package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Screen showing notifications supplied for the current user.
 * Allows searching by title and displays each notification's information.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.campsiteapp.ui.theme.CampGreen

//My uid: eb8b9f78fe93f113
@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    //Make sure to use the getNotificationsForUser function when passing a notification list
    notifications: List<NotificationLog>
) {
    var searchTitle by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        ScreenHeader(title = "All Notifications", onBack = { navController.popBackStack() })

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        )
        {
            TextField(
                value = searchTitle,
                onValueChange = { searchTitle = it },
                placeholder = { Text("Title") },
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp)
                    .testTag("searchTitle")
            )
        }

        LazyColumn {
            items(
                notifications.filter {
                    it.title.contains(searchTitle, ignoreCase = true)
                }
            ) { notification ->
                UserNotificationRow(
                    notification = notification,
                )
            }
        }
    }
}

@Composable
fun UserNotificationRow(
    notification: NotificationLog,
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(Color.LightGray, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = notification.title,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.testTag("notificationTitle_${notification.id}")
            )

            Text(
                text = "Sender: " + notification.senderName,
                color = Color.DarkGray,
            )

            Text(
                text = notification.message,
                color = Color.DarkGray,
            )
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun UserNotificationsPreview() {
//    val notificationRepository = NotificationRepository()
//    val notification1 = NotificationLog(id = "1",recipientId = "eb8b9f78fe93f113",senderName = "Joe", title = "Hello", message = "It's nice to meet you")
//    val notification2 = NotificationLog(id = "2", recipientId = "e849cb16f3f0a4f5",senderName = "Bob", title = "Bye", message = "Goodbye")
//    //notificationRepository.addNotification(notification1)
//    //notificationRepository.addNotification(notification2)
//    val notifications = notificationRepository.getNotificationsForUser("eb8b9f78fe93f113")
//
//    NotificationsScreen(
//        modifier = Modifier.fillMaxSize(),
//        notifications = notifications,
//        navController = rememberNavController(),
//    )
//}