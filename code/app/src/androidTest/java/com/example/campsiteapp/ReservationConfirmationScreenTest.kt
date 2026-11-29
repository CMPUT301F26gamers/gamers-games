package com.example.campsiteapp

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campsiteapp.ui.theme.CampsiteAppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class ReservationConfirmationScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val today = Date().toDay()
    private val reservation = Reservation(
        id = "abcdef1234567890",
        campsiteId = "c1",
        userId = "u1",
        startDay = today,
        endDay = today + 2
    )
    private val campsite = Campsite(id = "c1", name = "Lakeside")

    private fun show(campsite: Campsite? = this.campsite, onDone: () -> Unit = {}) {
        composeTestRule.setContent {
            CampsiteAppTheme {
                ReservationConfirmationScreen(
                    reservation = reservation,
                    campsite = campsite,
                    onDone = onDone
                )
            }
        }
    }

    @Test
    fun showsCampsiteNameDatesAndReference() {
        show()

        composeTestRule
            .onNodeWithTag("confirmationCampsite")
            .assertTextContains("Lakeside")

        composeTestRule
            .onNodeWithTag("confirmationDates")
            .assertTextContains(
                formatDayRange(reservation.startDay, reservation.endDay),
                substring = true
            )

        composeTestRule
            .onNodeWithTag("confirmationReference")
            .assertTextContains("ABCDEF12", substring = true)
    }

    @Test
    fun missingCampsite_showsFallbackName() {
        show(campsite = null)

        composeTestRule.onNodeWithTag("confirmationCampsite").assertTextContains("Unknown Campsite")
    }

    @Test
    fun doneButton_callsOnDone() {
        var done = false
        show(onDone = { done = true })

        composeTestRule.onNodeWithTag("confirmationDoneButton").performClick()
        assertTrue(done)
    }
}