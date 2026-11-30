package com.example.campsiteapp

import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * The date picker returns UTC midnight of the tapped day, so the
 * year/month/day are read in UTC and rebuilt in the local timezone.
 *
 * @param picked the date returned by the date picker
 * @return 00:00:00.000 local time of the picked day
 */
fun startOfPickedDay(picked: Date): Date {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = picked }
    return Calendar.getInstance().apply {
        clear()
        set(
            utc.get(Calendar.YEAR),
            utc.get(Calendar.MONTH),
            utc.get(Calendar.DAY_OF_MONTH),
            0, 0, 0
        )
    }.time
}

/**
 * @param picked the date returned by the date picker
 * @return 23:59:59.999 local time of the picked day
 */
fun endOfPickedDay(picked: Date): Date {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = picked }
    val nextMidnight = Calendar.getInstance().apply {
        clear()
        // Calendar is lenient, so day + 1 rolls into the next month if needed
        set(
            utc.get(Calendar.YEAR),
            utc.get(Calendar.MONTH),
            utc.get(Calendar.DAY_OF_MONTH) + 1,
            0, 0, 0
        )
    }
    return Date(nextMidnight.timeInMillis - 1)
}

const val DAY_MS = 86_400_000L

/** The date picker returns UTC midnight, so this is exact */
fun pickerMillisToDay(ms: Long): Int = Math.floorDiv(ms, DAY_MS).toInt()
/**
 * Converts a day number to UTC midnight milliseconds for the date picker.
 *
 * @param day The day number
 * @return UTC midnight in milliseconds
 */
fun dayToPickerMillis(day: Int): Long = day * DAY_MS

/** The local calendar day of a Date, as a day number */
fun Date.toDay(): Int {
    val local = Calendar.getInstance().apply { time = this@toDay }
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }
    return pickerMillisToDay(utc.timeInMillis)
}

/** Local midnight of a day number, for showing the date to the user */
fun Int.toDate(): Date {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = dayToPickerMillis(this@toDate) }
    return Calendar.getInstance().apply {
        clear()
        set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
    }.time
}

/**
 * Formats an inclusive range of day numbers for display, e.g. "Jan 5, 2027 – Jan 7, 2027".
 * A single-day range shows just one date.
 *
 * @param startDay first day (see [Date.toDay])
 * @param endDay last day, inclusive
 */
fun formatDayRange(startDay: Int, endDay: Int): String {
    val fmt = DateFormat.getDateInstance(DateFormat.MEDIUM)
    val start = fmt.format(startDay.toDate())
    val end = fmt.format(endDay.toDate())
    return if (startDay == endDay) start else "$start – $end"
}

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Formats an amount with a dollar sign and two decimal places using the current locale.
 *
 * @param amount The amount to display
 * @return The formatted price
 */
fun formatPrice(amount: Double): String =
    "\$" + String.format(Locale.getDefault(), "%.2f", amount)

/**
 * Formats the campsite's positive daily price with /day, or returns Free otherwise.
 */
fun Campsite.pricePerDayLabel(): String =
    if (pricePerDay > 0.0) "${formatPrice(pricePerDay)}/day" else "Free"