package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Screen where an admin reviews notification logs.
 * Supports searching by title and filtering by sender and recipient.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.campsiteapp.ui.theme.CampGreen

@Composable
fun AdminNotificationsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    notifications: List<NotificationLog>
) {
    var searchTitle by remember { mutableStateOf("") }
    var showFilters by remember { mutableStateOf(false) }
    var searchSender by remember { mutableStateOf("") }
    var searchRecipient by remember { mutableStateOf("") }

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
            FloatingActionButton(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .testTag("filterButton"),
                onClick = {
                    showFilters = !showFilters
                },
                containerColor = CampGreen,
                contentColor = Color.White
            ) {
                Text("Filters")
            }
        }

        if (showFilters) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                TextField(
                    value = searchRecipient,
                    onValueChange = { searchRecipient = it },
                    placeholder = { Text("Recipient") },
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp)
                        .testTag("searchRecipient")
                )
                TextField(
                    value = searchSender,
                    onValueChange = { searchSender = it },
                    placeholder = { Text("Sender") },
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp)
                        .testTag("searchSender")
                )
            }
        }

        LazyColumn {
            items(
                notifications.filter {
                    it.title.contains(searchTitle, ignoreCase = true) &&
                            it.senderName.contains(searchSender, ignoreCase = true) &&
                            it.recipientName.contains(searchRecipient, ignoreCase = true)
                }
            ) { notification ->
                NotificationRow(
                    notification = notification,
                )
            }
        }
    }
}

@Composable
fun NotificationRow(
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
                text = "Receiver: " + notification.recipientName,
                color = Color.DarkGray
            )

            Text(
                text = "Method: " + notification.method.toString(),
                color = Color.DarkGray
            )

            Text(
                text = "Type: " + notification.type.toString(),
                color = Color.DarkGray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminNotificationsPreview() {
    val Notifications = listOf(
        NotificationLog("1","1","2","Joe","Bob", title = "Hello", message = "Nice to Meet You"),
        NotificationLog("2","7","9","Trevor","M",title = "Bye",message="Goodbye")
    )


   AdminNotificationsScreen(
        modifier = Modifier.fillMaxSize(),
        notifications = Notifications,
        navController = rememberNavController(),
    )
}