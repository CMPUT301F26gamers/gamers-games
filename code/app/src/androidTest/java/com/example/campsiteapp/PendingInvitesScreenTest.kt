package com.example.campsiteapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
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

        campsiteRepo.addCampsite(Campsite(id = "camp-1", name = "Test Camp", ownerId = "owner-A"))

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

        composeTestRule.waitForIdle()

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
}