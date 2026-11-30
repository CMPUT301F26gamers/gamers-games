package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Shared reservations screen for entrants, campsite owners, and admins.
 * Groups reservations into Active, Past, and Cancelled tabs, with an All tab for admins.
 * Provides reservation details, chat access, and cancellation or rejection where allowed.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsiteapp.ui.theme.*
import java.util.Date

@Composable
fun MyReservationsScreen(
    profile: Profile,
    reservationRepo: ReservationRepository,
    campsiteRepo: CampsiteRepository,
    profilesRepository: ProfileRepository,
    notificationRepo: NotificationRepository? = null,
    isOwnerView: Boolean = false,
    isAdminView: Boolean = false,
    onOpenChat: (Reservation) -> Unit,
    onBack: () -> Unit
) {
    if (isAdminView && !profile.hasRole(Roles.ADMIN)) return

    val myCampsiteIds = campsiteRepo.getCampsitesByOwner(profile.uid).map { it.id }

    val myReservations = reservationRepo.reservations.filter { res ->
        if (isAdminView) true
        else if (isOwnerView) res.campsiteId in myCampsiteIds
        else res.userId == profile.uid
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = if (isAdminView) listOf("All", "Active", "Past", "Cancelled")
        else listOf("Active", "Past", "Cancelled")

    var reservationToCancel by remember { mutableStateOf<Reservation?>(null) }
    var reservationToReject by remember { mutableStateOf<Reservation?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(CampBackground)) {
        ScreenHeader(
            title = if (isAdminView) "All Reservations"
                else if (isOwnerView) "Campsite Reservations" else "My Reservations",
            onBack = onBack
        )

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = CampFieldGrey,
            contentColor = CampGreen
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == index) CampGreen else Color.DarkGray
                        )
                    }
                )
            }
        }

        // The end day is inclusive, so a reservation becomes past the next day.
        val today = Date().toDay()
        val displayList = if (isAdminView && selectedTab == 0) myReservations
        else when (if (isAdminView) selectedTab - 1 else selectedTab) {
            0 -> myReservations.filter { it.status == ReservationStatus.ACTIVE && it.endDay >= today }
            1 -> myReservations.filter {
                it.status == ReservationStatus.PAST ||
                    (it.status == ReservationStatus.ACTIVE && it.endDay < today)
            }.sortedByDescending { it.endDay }
            2 -> myReservations.filter { it.status == ReservationStatus.CANCELLED_BY_ENTRANT || it.status == ReservationStatus.REJECTED_BY_OWNER }
                .sortedByDescending { it.cancelledAt }
            else -> emptyList()
        }

        if (displayList.isEmpty()) {
            Text(
                "No reservations found.",
                color = Color.White,
                modifier = Modifier.padding(16.dp).testTag("emptyMessage")
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayList, key = { it.id }) { res ->
                    val campsiteName = campsiteRepo.get(res.campsiteId)?.name ?: "Unknown Campsite"
                    val entrantName =
                        profilesRepository.profiles.find { it.uid == res.userId }?.name
                            ?: res.userId

                    ReservationRow(
                        reservation = res,
                        campsiteName = campsiteName,
                        entrantName = entrantName,
                        isActive = res.status == ReservationStatus.ACTIVE && res.endDay >= today,
                        isOwnerView = isOwnerView,
                        isAdminView = isAdminView,
                        onCancelClick = { reservationToCancel = res },
                        onOpenChat = { onOpenChat(res) },
                        onRejectClick = { reservationToReject = res }
                    )
                }
            }
        }
    }

    reservationToReject?.let { res ->
        var reason by remember(res.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reservationToReject = null },
            title = { Text("Reject Reservation") },
            text = {
                Column {
                    Text("Are you sure you want to reject? This action cannot be undone and the dates will be freed up for others.")
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason (optional)") },
                        modifier = Modifier.testTag("rejectionReason")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("confirmRejection"),
                    onClick = {
                        reservationRepo.cancelReservation(res, rejectedByOwner = true) { success ->
                            if (success) {
                                val message = "Your reservation #${res.referenceNumber()} was rejected." +
                                    if (reason.isBlank()) "" else "\nReason: ${reason.trim()}"
                                notificationRepo?.addNotification(
                                    NotificationLog(
                                        id = "rejection_${res.id}",
                                        senderId = profile.uid,
                                        recipientId = res.userId,
                                        senderName = profile.name,
                                        recipientName = profilesRepository.profiles
                                            .find { it.uid == res.userId }?.name ?: res.userId,
                                        method = NotificationMethod.IN_APP,
                                        type = NotificationType.EVENT_UPDATE,
                                        title = "Reservation Rejected",
                                        message = message,
                                        timestamp = System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                        reservationToReject = null
                    }
                ) { Text("Yes, Reject", color = CampRed) }
            },
            dismissButton = {
                TextButton(onClick = {
                    reservationToReject = null
                }) { Text("Keep Reservation") }
            }
        )
    }

    reservationToCancel?.let { res ->
        AlertDialog(
            onDismissRequest = { reservationToCancel = null },
            title = { Text("Cancel Reservation") },
            text = { Text("Are you sure you want to cancel? This action cannot be undone and the dates will be freed up for others.") },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("confirmCancel"),
                    onClick = {
                        reservationRepo.cancelReservation(res)
                        reservationToCancel = null
                        val message = "Your reservation #${res.referenceNumber()} was cancelled."
                        notificationRepo?.addNotification(
                            NotificationLog(
                                id = "cancellation_${res.id}",
                                senderId = profile.uid,
                                recipientId = res.userId,
                                senderName = profile.name,
                                recipientName = profilesRepository.profiles
                                    .find { it.uid == res.userId }?.name ?: res.userId,
                                method = NotificationMethod.IN_APP,
                                type = NotificationType.EVENT_UPDATE,
                                title = "Reservation Cancelled",
                                message = message,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }
                ) { Text("Yes, Cancel", color = CampRed) }
            },
            dismissButton = {
                TextButton(onClick = {
                    reservationToCancel = null
                }) { Text("Keep Reservation") }
            }
        )
    }
}

@Composable
fun ReservationRow(
    reservation: Reservation,
    campsiteName: String,
    entrantName: String,
    isActive: Boolean,
    isOwnerView: Boolean,
    isAdminView: Boolean = false,
    onCancelClick: () -> Unit,
    onOpenChat: () -> Unit,
    onRejectClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CampFieldGrey, RoundedCornerShape(12.dp))
            .padding(16.dp)
            .testTag("reservationCard_${reservation.id}")
    ) {
        Text(campsiteName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)

        if (isOwnerView || isAdminView) {
            Text("Entrant: $entrantName", fontSize = 14.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
        }
        Text("Ref: #${reservation.referenceNumber()}", fontSize = 14.sp, color = Color.DarkGray)

        Text("Dates: ${formatDayRange(reservation.startDay, reservation.endDay)}", fontSize = 14.sp, color = Color.Black)

        if (reservation.pricePerDay > 0.0) {
            Text("Total: ${formatPrice(reservation.totalPrice())}", fontSize = 14.sp, color = Color.Black)
        }

        if (isActive || isAdminView) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isOwnerView && !isAdminView) {
                    Button(
                        onClick = onCancelClick,
                        colors = ButtonDefaults.buttonColors(containerColor = CampRed),
                        modifier = Modifier.weight(1f)
                            .testTag("cancelButton_${reservation.id}")
                    ) {
                        Text("Cancel Reservation")
                    }
                }
                Button(
                    onClick = onOpenChat,
                    colors = ButtonDefaults.buttonColors(containerColor = CampGreen),
                    modifier = Modifier.weight(1f)
                        .testTag("openChatButton_${reservation.id}")
                ) {
                    Text("Open Chat")
                }
                if (isActive && isOwnerView && !isAdminView) {
                    Button(
                        onClick = onRejectClick,
                        colors = ButtonDefaults.buttonColors(containerColor = CampRed),
                        modifier = Modifier.weight(1f)
                            .testTag("rejectButton_${reservation.id}")
                    ) {
                        Text("Reject Reservation")
                    }
                }
            }
        }
        if (!isActive) {
            val statusText = when (reservation.status) {
                ReservationStatus.CANCELLED_BY_ENTRANT -> "Cancelled by entrant"
                ReservationStatus.REJECTED_BY_OWNER -> "Rejected by owner"
                ReservationStatus.PAST -> "Past"
                ReservationStatus.ACTIVE -> "Past" // The stay ended, though Firestore still has ACTIVE.
            }
            Text(
                text = "Status: $statusText",
                color = if (statusText == "Past") Color.Gray else CampRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}