package com.example.campsiteapp

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.campsiteapp.ui.theme.CampsiteAppTheme
import org.junit.Rule
import org.junit.Test
import java.util.Date

class BookedDatesScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun showScreen(reservations: List<Reservation>) {
        rule.setContent {
            CampsiteAppTheme {
                BookedDatesScreen(
                    campsite = Campsite(id = "c1", name = "Lakeside"),
                    reservations = reservations,
                    names = mapOf("u1" to "Alex P."),
                    onBack = {}
                )
            }
        }
    }

    @Test
    fun noReservations_showsMessageInsteadOfCalendar() {
        showScreen(emptyList())
        rule.onNodeWithTag("noBookedDates").assertExists()
        rule.onNodeWithTag("bookedCalendar").assertDoesNotExist()
    }

    @Test
    fun withReservations_showsCalendar() {
        val today = Date().toDay()
        showScreen(listOf(Reservation("r1", "L1", "c1", "u1", today, today + 1, ReservationStatus.ACTIVE)))
        rule.onNodeWithTag("bookedCalendar").assertExists()
        rule.onNodeWithTag("noBookedDates").assertDoesNotExist()
        rule.onNodeWithText("Tap a booked date to see the reservation").assertExists()
    }
}
