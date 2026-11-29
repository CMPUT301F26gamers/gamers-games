package com.example.campsiteapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class PendingInvitesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testOwner = Profile(uid = "owner-B", roles = mutableListOf(Roles.OWNER))
    private lateinit var lotteryRepo: LotteryRepository
    private lateinit var campsiteRepo: CampsiteRepository

    @Before
    fun setUp() {
        lotteryRepo = LotteryRepository()
        campsiteRepo = CampsiteRepository()

        // Create a dummy campsite
        campsiteRepo.addCampsite(Campsite(id = "camp-1", name = "Test Camp", ownerId = "owner-A"))

        // Create a dummy lottery with a pending invite for "owner-B"
        val lottery = Lottery(
            id = "lottery-1",
            ownerId = "owner-A",
            campsiteIds = mutableListOf("camp-1"),
            lotteryStart = Date(),
            lotteryEnd = Date()
        )
        lottery.pendingInvites.add("owner-B")

        lotteryRepo.lotteries.add(lottery)
    }

    @Test
    fun inviteCard_displaysCampsiteNameAndButtons() {
        composeTestRule.setContent {
            PendingInvitesScreen(
                profile = testOwner,
                lotteryRepo = lotteryRepo,
                campsiteRepo = campsiteRepo,
                onBack = {}
            )
        }

        composeTestRule
            .onNodeWithTag("inviteCard_lottery-1")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("acceptInvite_lottery-1")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("declineInvite_lottery-1")
            .assertIsDisplayed()
    }

    @Test
    fun clickingAccept_updatesRepo() {
        composeTestRule.setContent {
            PendingInvitesScreen(
                profile = testOwner,
                lotteryRepo = lotteryRepo,
                campsiteRepo = campsiteRepo,
                onBack = {}
            )
        }

        // 1. Ensure the UI is fully loaded
        composeTestRule.waitForIdle()

        // 2. Scroll to the button before clicking it
        composeTestRule
            .onNodeWithTag("acceptInvite_lottery-1")
            .performScrollTo() // <-- ADD THIS
            .performClick()

        // 3. Wait for the background DB update to reflect in the UI
        composeTestRule.waitForIdle() // <-- ADD THIS

        // 4. Now check the repo state
        val lottery = lotteryRepo.findLottery("lottery-1")

        assertTrue(lottery?.pendingInvites?.isEmpty() == true)
        assertTrue(lottery?.coOwnerIds?.contains("owner-B") == true)
    }
}