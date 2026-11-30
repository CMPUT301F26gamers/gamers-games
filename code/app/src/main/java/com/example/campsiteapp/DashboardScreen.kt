package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Main menu showing navigation options for the current user's roles.
 * Entrants, owners, and admins receive the buttons for their available features.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController

@Composable
fun DashboardScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val profile = AppUser.profile

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        // Green header
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color(0xFF006838))
        )

        Text(
            text = "Dashboard",
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier.padding(20.dp)
        )

        // Common features
        DashboardButton("Campsites", navController, "campsites")
        DashboardButton("My Profile", navController, "profile")
        DashboardButton("Notifications", navController, "userNotifications")
        Button(
            onClick = {
                navController.navigate("scanner")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.LightGray,
                contentColor = Color.Black
            )
        ) {
            Text("Scan Campsite QR")
        }

        // Entrant features
        if (profile?.hasRole(Roles.ENTRANT) == true) {
            DashboardButton("Pending Reservations", navController, "pendingReservations")
            DashboardButton("My Reservations", navController, "myReservations")
        }

        // Owner features
        if (profile?.hasRole(Roles.OWNER) == true) {
//             if (profile?.hasRole(Roles.OWNER) == true) {
            DashboardButton("My Campsites", navController, "ownerCampsites")
            DashboardButton("Create Lottery", navController, "createLottery")
            DashboardButton("My Lotteries", navController, "ownerLotteries")
            DashboardButton("Lottery Invites", navController, "pendingInvites")
//             }
            DashboardButton("Register Campsite", navController, "registerCampsite")
            DashboardButton("Lottery Waitlist", navController, "selectLotteryForWaitlist")
            DashboardButton("View Reservations", navController, "ownerReservations")
            DashboardButton("Sent Notifications", navController, "sentNotifications")
        }

        // Admin features
        if (profile?.hasRole(Roles.ADMIN) == true) {
            DashboardButton("View All Reservations", navController, "allReservations")
            DashboardButton("Profiles", navController, "browseProfiles")
            DashboardButton("Images", navController, "browseImages")
//            DashboardButton("Images",  navController, "")
            DashboardButton("Notification Logs", navController, "adminNotifications")
        }

        }
        // Green footer
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color(0xFF006838))
        )
    }
}

@Composable
fun DashboardButton(
    text: String,
    navController: NavController,
    nextPage: String
) {
    Button(
        onClick = { navController.navigate(nextPage) { launchSingleTop = true } },
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.LightGray,
            contentColor = Color.Black
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(text)
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(
        navController = NavController(LocalContext.current)
    )
}