package com.example.campsiteapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test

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
        campsiteRepo = CampsiteRepository()
        profilesRepo = ProfileRepository(mockCollection)

        // Inject our dummy data
        campsiteRepo.addCampsite(Campsite(id = "camp-1", name = "Test Camp", ownerId = "owner-1"))
        profilesRepo.profiles.toMutableList().add(testEntrant)

        val res = Reservation(
            id = "res-123",
            campsiteId = "camp-1",
            userId = "entrant-1",
            startDay = 100,
            endDay = 105,
            status = ReservationStatus.ACTIVE
        )
        reservationRepo.reservations.add(res)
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
                onBack = {}
            )
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reservationCard_res-123").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("cancelButton_res-123").performScrollTo().performClick()

        composeTestRule.onNodeWithTag("confirmCancel").assertIsDisplayed()
    }

    @Test
    fun ownerView_showsRejectButtonAndTabs() {
        composeTestRule.setContent {
            MyReservationsScreen(
                profile = testOwner,
                reservationRepo = reservationRepo,
                campsiteRepo = campsiteRepo,
                profilesRepository = profilesRepo,
                isOwnerView = true,
                onBack = {}
            )
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("rejectButton_res-123").performScrollTo().performClick()

        composeTestRule.onNodeWithTag("confirmReject").assertIsDisplayed()
    }
}