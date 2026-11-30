package com.example.campsiteapp

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import io.mockk.mockk
import io.mockk.every
import io.mockk.verify
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class MyReservationsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var reservationRepo: ReservationRepository
    private lateinit var campsiteRepo: CampsiteRepository
    private lateinit var profilesRepo: ProfileRepository

    private val testEntrant = Profile(uid = "entrant-1", name = "John Camp")
    private val testOwner = Profile(uid = "owner-1", name = "Jane Owner", roles = mutableListOf(Roles.OWNER))

    @Before
    fun setUp() {
        val mockFirestore = mockk<FirebaseFirestore>(relaxed = true)
        val mockCollection = mockk<CollectionReference>(relaxed = true)

        reservationRepo = ReservationRepository(mockFirestore)
        campsiteRepo = mockk(relaxed = true)
        profilesRepo = ProfileRepository(mockCollection)

        // Inject our dummy data
        val campsite = Campsite(id = "camp-1", name = "Test Camp", ownerId = "owner-1")
        every { campsiteRepo.getCampsitesByOwner("owner-1") } returns listOf(campsite)
        every { campsiteRepo.get("camp-1") } returns campsite
        profilesRepo.profiles.toMutableList().add(testEntrant)

        val res = Reservation(
            id = "res-123",
            campsiteId = "camp-1",
            userId = "entrant-1",
            startDay = Date().toDay(),
            endDay = Date().toDay() + 5,
            status = ReservationStatus.ACTIVE
        )
        reservationRepo.reservations.add(res)
    }
    // The two following tests were implemented by Codex (2026-11-29). The prompt was:
    // "Implement simple tests for rejecting and chat implementations"
    @Test
    fun entrantOpenChatPassesTheReservation() {
        var opened: Reservation? = null
        composeTestRule.setContent {
            MyReservationsScreen(
                profile = testEntrant,
                reservationRepo = reservationRepo,
                campsiteRepo = campsiteRepo,
                profilesRepository = profilesRepo,
                onOpenChat = { opened = it },
                onBack = {}
            )
        }

        composeTestRule.onNodeWithTag("openChatButton_res-123")
            .performScrollTo().performClick()
        composeTestRule.runOnIdle { assertEquals("res-123", opened?.id) }
    }

    @Test
    fun ownerRejectSendsReasonToEntrantAfterSuccess() {
        val notifications = mockk<NotificationRepository>(relaxed = true)
        val saved = slot<NotificationLog>()
        every { notifications.addNotification(capture(saved)) } returns Unit
        reservationRepo = mockk(relaxed = true)
        every { reservationRepo.reservations } returns mutableStateListOf(
            Reservation(id = "res-123", campsiteId = "camp-1", userId = testEntrant.uid,
                startDay = Date().toDay(), endDay = Date().toDay() + 5)
        )
        every {
            reservationRepo.cancelReservation(any(), true, any())
        } answers {
            thirdArg<(Boolean) -> Unit>().invoke(true)
        }

        composeTestRule.setContent {
            MyReservationsScreen(
                profile = testOwner,
                reservationRepo = reservationRepo,
                campsiteRepo = campsiteRepo,
                profilesRepository = profilesRepo,
                notificationRepo = notifications,
                isOwnerView = true,
                onOpenChat = {},
                onBack = {}
            )
        }

        composeTestRule.onNodeWithTag("rejectButton_res-123")
            .performScrollTo().performClick()
        composeTestRule.onNodeWithTag("rejectionReason").performTextInput("Storm damage")
        composeTestRule.onNodeWithTag("confirmRejection").performClick()

        verify { reservationRepo.cancelReservation(any(), true, any()) }
        composeTestRule.runOnIdle {
            assertEquals("entrant-1", saved.captured.recipientId)
            assertEquals("owner-1", saved.captured.senderId)
            assertEquals("Reservation Rejected", saved.captured.title)
            assertEquals(true, saved.captured.message.contains("Storm damage"))
        }
    }

    @Test
    fun entrantView_showsCancelButtonAndDialog() {
        composeTestRule.setContent {
            MyReservationsScreen(
                profile = testEntrant,
                reservationRepo = reservationRepo,
                campsiteRepo = campsiteRepo,
                profilesRepository = profilesRepo,
                isOwnerView = false,
                onOpenChat = {},
                onBack = {}
            )
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reservationCard_res-123").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("cancelButton_res-123").performScrollTo().performClick()

        composeTestRule.onNodeWithTag("confirmCancel").assertIsDisplayed()
    }
}