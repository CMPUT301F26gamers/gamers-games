package com.example.campsiteapp

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.campsiteapp.ui.theme.CampBackground
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsiteapp.ui.theme.CampFieldGrey
import com.example.campsiteapp.ui.theme.CampGreen

/**
 * Displays the reservation confirmation screen after a campsite reservation
 * has been successfully completed
 * The screen shows a confirmation message along with the campsite name,
 * reservation dates, and reservation reference number. It also provides
 * a Done button to return to the previous screen
 */
@Composable
fun ReservationConfirmationScreen(
    reservation: Reservation,
    campsite: Campsite?,
    onDone: () -> Unit,
    notificationRepo: NotificationRepository? = null,
    profilesRepository: ProfileRepository? = null
) {
    BackHandler(onBack = onDone)
    LaunchedEffect(reservation.id) {
        notificationRepo?.addNotification(
            NotificationLog(
                id = "confirmation_${reservation.id}",
                senderId = campsite?.ownerId ?: String(),
                recipientId = reservation.userId,
                senderName = "System",
                recipientName = profilesRepository?.profiles
                    ?.find { it.uid == reservation.userId }?.name ?: reservation.userId,
                method = NotificationMethod.IN_APP,
                type = NotificationType.EVENT_UPDATE,
                title = "Reservation Confirmed",
                message = "Your reservation for ${campsite?.name} has been confirmed for ${formatDayRange(reservation.startDay, reservation.endDay)}.",
                timestamp = System.currentTimeMillis()
            )
        )
    }


    Column(Modifier.fillMaxSize().background(CampBackground)) {
        ScreenHeader(title = "Reservation Confirmed", onBack = onDone)

        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(CampFieldGrey, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text("You're booked!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CampGreen)
            Spacer(Modifier.height(12.dp))
            Text(
                campsite?.name ?: "Unknown Campsite",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black,
                modifier = Modifier.testTag("confirmationCampsite")
            )
            Text(
                "Dates: " + formatDayRange(reservation.startDay, reservation.endDay),
                color = Color.Black,
                modifier = Modifier.testTag("confirmationDates")
            )
            if (reservation.pricePerDay > 0.0) {
                Text(
                    "Total: ${formatPrice(reservation.totalPrice())} " +
                            "(${reservation.days()} days × ${formatPrice(reservation.pricePerDay)})",
                    color = Color.Black,
                    modifier = Modifier.testTag("confirmationTotal")
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Reference: #${reservation.referenceNumber()}",
                fontWeight = FontWeight.Bold, color = Color.Black,
                modifier = Modifier.testTag("confirmationReference")
            )
        }

        Button(
            onClick = onDone,
            colors = ButtonDefaults.buttonColors(containerColor = CampGreen, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(48.dp).testTag("confirmationDoneButton")
        ) { Text("Done", fontWeight = FontWeight.Bold) }
    }
}