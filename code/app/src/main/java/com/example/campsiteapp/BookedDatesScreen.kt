package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Screen showing a campsite's booked dates on a calendar.
 * Selecting a booked day shows the associated reservation information.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.campsiteapp.ui.theme.CampBackground
import com.example.campsiteapp.ui.theme.CampGreen
import com.example.campsiteapp.ui.theme.CampGreenLight
import com.example.campsiteapp.ui.theme.CampLabelGrey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookedDatesScreen(
    campsite: Campsite,
    reservations: List<Reservation>,
    names: Map<String, String>,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(CampBackground)) {
        ScreenHeader(title = campsite.name + " Booked Dates", onBack = onBack)

        if (reservations.isEmpty()) {
            Text(
                "No booked dates yet",
                color = Color.White,
                modifier = Modifier.padding(16.dp).testTag("noBookedDates")
            )
        } else key(reservations) {
            val state = rememberDatePickerState(
                initialDisplayedMonthMillis = dayToPickerMillis(reservations.minOf { it.startDay }),
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) =
                        reservationOn(pickerMillisToDay(utcTimeMillis), reservations) != null
                    override fun isSelectableYear(year: Int) = true
                }
            )

            DatePicker(
                state = state,
                title = null,
                showModeToggle = false,
                modifier = Modifier.testTag("bookedCalendar"),
                colors = DatePickerDefaults.colors(
                    containerColor = CampBackground,
                    headlineContentColor = Color.White,
                    weekdayContentColor = CampGreenLight,
                    subheadContentColor = Color.White,
                    dayContentColor = CampGreenLight,
                    disabledDayContentColor = CampLabelGrey,
                    selectedDayContentColor = Color.White,
                    selectedDayContainerColor = CampGreen,
                    todayContentColor = Color.White,
                    todayDateBorderColor = CampLabelGrey
                )
            )

            val selected = state.selectedDateMillis?.let { reservationOn(pickerMillisToDay(it), reservations) }
            Column(Modifier.padding(16.dp)) {
                if (selected == null) {
                    Text("Tap a booked date to see the reservation", color = Color.White)
                } else {
                    Text("Entrant: " + (names[selected.userId] ?: selected.userId), color = Color.White, modifier = Modifier.testTag("bookedEntrant"))
                    Text("Guests: " + campsite.numGuests, color = Color.White)
                    Text("Reference: " + selected.referenceNumber(), color = Color.White)
                    Text("Agreed to rules: " + if (selected.agreedToRules) "Yes" else "No", color = Color.White)
                    if (selected.pricePerDay > 0.0) {
                        Text("Total: " + formatPrice(selected.totalPrice()), color = Color.White)
                    }
                }
            }
        }
    }
}