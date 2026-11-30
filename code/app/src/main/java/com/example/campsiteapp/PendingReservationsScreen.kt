package com.example.campsiteapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsiteapp.ui.theme.CampBackground
import com.example.campsiteapp.ui.theme.CampError
import com.example.campsiteapp.ui.theme.CampFieldGrey
import java.text.DateFormat

/**
 * Screen where an entrant sees the campsites they were drawn for and still have to
 * reserve or decline
 *
 * Each row is one campsite from a lottery the user won. Tapping a row opens
 * [ReservationScreen]. When the list is empty a message is shown.
 * All data comes from the repositories
 */
@Composable
fun PendingReservationsScreen(
    userId: String,
    lotteryRepo: LotteryRepository,
    campsiteRepo: CampsiteRepository,
    onPick: (lotteryId: String, campsiteId: String) -> Unit,
    onBack: () -> Unit
) {
    val won = lotteryRepo.pendingLotteries(userId)
    val fmt = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }

    Column(Modifier.fillMaxSize().background(CampBackground)) {
        ScreenHeader(title = "Pending Reservations", onBack = onBack)

        // Greyed out when there is nothing to interact with
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("pendingSection")
        ) {
            if (won.isEmpty()) {
                Text(
                    "You have no pending reservations",
                    color = Color.White,
                    modifier = Modifier.testTag("emptyPending")
                )
            }
            won.forEach { lottery ->
                val confirmed = lottery.confirmedCampsites(campsiteRepo)
                confirmed.forEach { campsiteId ->
                    val campsite = campsiteRepo.get(campsiteId)
                    val name = campsite?.name ?: campsiteId
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .background(CampFieldGrey, RoundedCornerShape(12.dp))
                            .clickable { onPick(lottery.id, campsiteId) }
                            .padding(12.dp)
                            .testTag("pendingRow_$campsiteId")
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.Black
                            )
                            Text(
                                "Stay: ${fmt.format(lottery.lotteryStart)} – ${fmt.format(lottery.lotteryEnd)}",
                                color = Color.DarkGray, fontSize = 13.sp
                            )
                            Text(
                                campsite?.pricePerDayLabel() ?: "",
                                color = Color.DarkGray, fontSize = 13.sp
                            )

                            if (confirmed.size > 1) {
                                Text(
                                    "Note: Booking this forfeits the others in this lottery.",
                                    color = CampError,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}