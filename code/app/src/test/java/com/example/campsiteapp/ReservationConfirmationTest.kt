package com.example.campsiteapp

import org.junit.Assert
import org.junit.Test
import java.text.DateFormat
import java.util.Date

class ReservationConfirmationTest {

    @Test
    fun referenceNumber_isFirstEightCharsUppercase() {
        val r = Reservation(id = "abcdef1234567890")
        Assert.assertEquals("ABCDEF12", r.referenceNumber())
    }

    @Test
    fun formatDayRange_sameDay_showsSingleDate() {
        val today = Date().toDay()
        val expected = DateFormat.getDateInstance(DateFormat.MEDIUM).format(today.toDate())

        Assert.assertEquals(expected, formatDayRange(today, today))
    }

    @Test
    fun formatDayRange_multipleDays_showsRange() {
        val today = Date().toDay()
        val result = formatDayRange(today, today + 2)

        Assert.assertTrue(result.contains("–"))
        Assert.assertFalse(result.startsWith("–"))
    }
}