package com.example.campsiteapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsiteapp.ui.theme.CampBackground
import com.example.campsiteapp.ui.theme.CampFieldGrey
import com.example.campsiteapp.ui.theme.CampGreen
import com.example.campsiteapp.ui.theme.CampRed
import java.text.DateFormat

/**
 * Screen where a campsite owner sees pending invitations to join other owners' lotteries
 *
 * @param profile The current user's profile
 * @param lotteryRepo The repository to fetch pending invites and send accept/decline actions
 * @param campsiteRepo The repository to look up campsite names for display
 * @param onBack Callback to navigate back
 */
@Composable
fun PendingInvitesScreen(
    profile: Profile,
    lotteryRepo: LotteryRepository,
    campsiteRepo: CampsiteRepository,
    onBack: () -> Unit
) {
    val invites = lotteryRepo.lotteries.filter { profile.uid in it.pendingInvites }
    val fmt = DateFormat.getDateInstance(DateFormat.MEDIUM)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CampBackground)
    ) {
        ScreenHeader(title = "Lottery Invites", onBack = onBack)

        if (invites.isEmpty()) {
            Text(
                text = "You have no pending lottery invites.",
                color = Color.White,
                modifier = Modifier
                    .padding(16.dp)
                    .testTag("emptyInvites")
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(invites, key = { it.id }) { lottery ->
                    val campsiteName = campsiteRepo.get(lottery.campsiteIds.firstOrNull())?.name ?: "Unknown Campsite"

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CampFieldGrey, RoundedCornerShape(12.dp))
                            .padding(16.dp)
                            .testTag("inviteCard_${lottery.id}")
                    ) {
                        Text(
                            text = "Invitation to join a lottery!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Campsite: $campsiteName",
                            fontSize = 16.sp,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "Stay Dates: ${fmt.format(lottery.lotteryStart)} - ${fmt.format(lottery.lotteryEnd)}",
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { lotteryRepo.acceptInvite(lottery.id, profile.uid) },
                                colors = ButtonDefaults.buttonColors(containerColor = CampGreen),
                                modifier = Modifier.weight(1f).testTag("acceptInvite_${lottery.id}")
                            ) {
                                Text("Accept")
                            }
                            Button(
                                onClick = { lotteryRepo.declineInvite(lottery.id, profile.uid) },
                                colors = ButtonDefaults.buttonColors(containerColor = CampRed),
                                modifier = Modifier.weight(1f).testTag("declineInvite_${lottery.id}")
                            ) {
                                Text("Decline")
                            }
                        }
                    }
                }
            }
        }
    }
}