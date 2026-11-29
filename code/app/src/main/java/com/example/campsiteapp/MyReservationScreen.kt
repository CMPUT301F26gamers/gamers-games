package com.example.campsiteapp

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

@Composable
fun MyReservationsScreen(
    profile: Profile,
    reservationRepo: ReservationRepository,
    campsiteRepo: CampsiteRepository,
    profilesRepository: ProfileRepository,
    isOwnerView: Boolean = false,
    onBack: () -> Unit
) {
    val myCampsiteIds = campsiteRepo.getCampsitesByOwner(profile.uid).map { it.id }

    // Base list of reservations relevant to this user
    val myReservations = reservationRepo.reservations.filter { res ->
        if (isOwnerView) res.campsiteId in myCampsiteIds
        else res.userId == profile.uid
    }

    // State for the Owner Tabs
    var selectedTab by remember { mutableIntStateOf(0) }
    val ownerTabs = listOf("Active", "Past", "Cancelled")

    // State for dialogs
    var reservationToCancel by remember { mutableStateOf<Reservation?>(null) }
    var reservationToReject by remember { mutableStateOf<Reservation?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(CampBackground)) {
        ScreenHeader(title = if (isOwnerView) "Campsite Reservations" else "My Reservations", onBack = onBack)

        if (isOwnerView) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = CampFieldGrey,
                contentColor = CampGreen
            ) {
                ownerTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.Bold, color = if (selectedTab == index) CampGreen else Color.DarkGray) }
                    )
                }
            }
        }

        val displayList = if (isOwnerView) {
            when (selectedTab) {
                0 -> myReservations.filter { it.status == ReservationStatus.ACTIVE }
                1 -> myReservations.filter { it.status == ReservationStatus.PAST }
                2 -> myReservations.filter { it.status == ReservationStatus.CANCELLED_BY_ENTRANT || it.status == ReservationStatus.REJECTED_BY_OWNER }
                else -> emptyList()
            }
        } else {
            // Entrant view split
            if (selectedTab == 0) myReservations.filter { it.status == ReservationStatus.ACTIVE }
            else myReservations.filter { it.status != ReservationStatus.ACTIVE }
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
                    val entrantName = profilesRepository.profiles.find { it.uid == res.userId }?.name ?: res.userId

                    ReservationRow(
                        reservation = res,
                        campsiteName = campsiteName,
                        entrantName = entrantName,
                        isActive = res.status == ReservationStatus.ACTIVE,
                        isOwnerView = isOwnerView,
                        onCancelClick = { reservationToCancel = res },
                        onRejectClick = { reservationToReject = res }
                    )
                }
            }
        }
    }

    reservationToCancel?.let { res ->
        AlertDialog(
            onDismissRequest = { reservationToCancel = null },
            title = { Text("Cancel Reservation") },
            text = { Text("Are you sure you want to cancel? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("confirmCancel"),
                    onClick = {
                        reservationRepo.cancelReservation(res)
                        reservationToCancel = null
                    }
                ) { Text("Yes, Cancel", color = CampRed) }
            },
            dismissButton = { TextButton(onClick = { reservationToCancel = null }) { Text("Keep Reservation") } }
        )
    }

    reservationToReject?.let { res ->
        AlertDialog(
            onDismissRequest = { reservationToReject = null },
            title = { Text("Reject Reservation") },
            text = { Text("Are you sure you want to reject this reservation? The entrant will be notified.") },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("confirmReject"),
                    onClick = {
                        reservationRepo.rejectReservation(res)
                        reservationToReject = null
                    }
                ) { Text("Reject", color = CampRed) }
            },
            dismissButton = { TextButton(onClick = { reservationToReject = null }) { Text("Cancel") } }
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
    onCancelClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CampFieldGrey, RoundedCornerShape(12.dp))
            .padding(16.dp)
            .testTag("reservationCard_${reservation.id}")
    ) {
        Text(campsiteName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)

        // Owner sees who booked it. Entrant just sees the reference number.
        if (isOwnerView) {
            Text("Entrant: $entrantName", fontSize = 14.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
        } else {
            Text("Ref: #${reservation.id.take(8).uppercase()}", fontSize = 14.sp, color = Color.DarkGray)
        }

        Text("Days: ${reservation.startDay} to ${reservation.endDay}", fontSize = 14.sp, color = Color.Black)

        if (isActive) {
            Spacer(modifier = Modifier.height(12.dp))
            if (isOwnerView) {
                Button(
                    onClick = onRejectClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CampRed),
                    modifier = Modifier.testTag("rejectButton_${reservation.id}")
                ) {
                    Text("Reject Reservation")
                }
            } else {
                Button(
                    onClick = onCancelClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CampRed),
                    modifier = Modifier.testTag("cancelButton_${reservation.id}")
                ) {
                    Text("Cancel Reservation")
                }
            }
        } else {
            val statusText = when (reservation.status) {
                ReservationStatus.CANCELLED_BY_ENTRANT -> "Cancelled by entrant"
                ReservationStatus.REJECTED_BY_OWNER -> "Rejected by owner"
                ReservationStatus.PAST -> "Past"
                else -> ""
            }
            Text(
                text = "Status: $statusText",
                color = if (reservation.status == ReservationStatus.PAST) Color.Gray else CampRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}