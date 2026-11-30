package com.example.campsiteapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

/**
 * state for editing an existing lottery
 * prefilled from the lottery and saves through [LotteryRepository.updateLottery]
 */
class EditLotteryViewModel(
    private val repo: LotteryRepository,
    private val lotteryId: String
) : ViewModel() {

    private val lottery = repo.findLottery(lotteryId)

    private var _selectedCampsiteIds by mutableStateOf(lottery?.campsiteIds?.toList() ?: emptyList())
    private var _winnersText by mutableStateOf(lottery?.numWinners?.toString() ?: "1")
    private var _capacityText by mutableStateOf(lottery?.waitlistCapacity?.toString() ?: "")
    private var _registrationStart by mutableStateOf(lottery?.registrationStart)
    private var _registrationEnd by mutableStateOf(lottery?.registrationEnd)
    private var _bookingStart by mutableStateOf(lottery?.bookingStart)
    private var _bookingEnd by mutableStateOf(lottery?.bookingEnd)
    private var _stayStart by mutableStateOf(lottery?.lotteryStart)
    private var _stayEnd by mutableStateOf(lottery?.lotteryEnd)
    private var _error by mutableStateOf(if (lottery == null) "Lottery not found" else null)
    private var _isSaving by mutableStateOf(false)
    private var _saved by mutableStateOf(false)

    // "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
    /**
     * Gets the campsite IDs currently selected in the form.
     */
    fun getSelectedCampsiteIds(): List<String> = _selectedCampsiteIds
    /**
     * Gets the number of winners as entered in the form.
     */
    fun getWinnersText(): String = _winnersText
    /**
     * Gets the waitlist capacity text; an empty value represents no limit.
     */
    fun getCapacityText(): String = _capacityText
    /**
     * Gets the selected registration start, or null if unset.
     */
    fun getRegistrationStart(): Date? = _registrationStart
    /**
     * Gets the selected registration end, or null if unset.
     */
    fun getRegistrationEnd(): Date? = _registrationEnd
    /**
     * Gets the selected booking start, or null if unset.
     */
    fun getBookingStart(): Date? = _bookingStart
    /**
     * Gets the selected booking end, or null if unset.
     */
    fun getBookingEnd(): Date? = _bookingEnd
    /**
     * Gets the selected stay start, or null if unset.
     */
    fun getStayStart(): Date? = _stayStart
    /**
     * Gets the selected stay end, or null if unset.
     */
    fun getStayEnd(): Date? = _stayEnd
    /**
     * Gets the current validation or save error, or null if there is none.
     */
    fun getError(): String? = _error
    /**
     * Reports whether a save request is in progress.
     */
    fun isSaving(): Boolean = _isSaving
    /**
     * Reports whether changes were saved and the success event is awaiting handling.
     */
    fun isSaved(): Boolean = _saved

    /**
     * Adds a campsite ID to the form selection and clears the current error.
     *
     * @param id The campsite ID to add
     */
    fun addCampsite(id: String) { _selectedCampsiteIds = _selectedCampsiteIds + id; _error = null }
    /**
     * Removes a campsite ID from the form selection and clears the current error.
     *
     * @param id The campsite ID to remove
     */
    fun removeCampsite(id: String) { _selectedCampsiteIds = _selectedCampsiteIds - id; _error = null }
    /**
     * Updates the winners input and clears the current error.
     *
     * @param text The entered number of winners
     */
    fun onWinnersChange(text: String) { _winnersText = text; _error = null }
    /**
     * Updates the capacity input and clears the current error.
     *
     * @param text The entered capacity, or empty for no limit
     */
    fun onCapacityChange(text: String) { _capacityText = text; _error = null }

    /**
     * Sets the registration period and clears the later booking and stay periods.
     * Picker dates are converted to the start and end of their local calendar days.
     *
     * @param start The selected first registration date
     * @param end The selected last registration date
     */
    fun setRegistrationPeriod(start: Date, end: Date) {
        _registrationStart = startOfPickedDay(start)
        _registrationEnd = endOfPickedDay(end)
        _bookingStart = null; _bookingEnd = null
        _stayStart = null; _stayEnd = null
        _error = null
    }

    /**
     * Sets the booking period and clears the later stay period.
     * Picker dates are converted to the start and end of their local calendar days.
     *
     * @param start The selected first booking date
     * @param end The selected last booking date
     */
    fun setBookingPeriod(start: Date, end: Date) {
        _bookingStart = startOfPickedDay(start)
        _bookingEnd = endOfPickedDay(end)
        _stayStart = null; _stayEnd = null
        _error = null
    }

    /**
     * Sets the stay period using the start and end of the selected local days.
     *
     * @param start The selected first stay date
     * @param end The selected last stay date
     */
    fun setStayPeriod(start: Date, end: Date) {
        _stayStart = startOfPickedDay(start)
        _stayEnd = endOfPickedDay(end)
        _error = null
    }

    /**
     * Clears the saved flag after the screen handles successful saving.
     */
    fun onSavedHandled() { _saved = false }

    /**
     * Validates the form and asks the repository to update the lottery.
     * Updates the saving, error, and saved state for the screen.
     */
    fun save() {
        val winners = _winnersText.toIntOrNull()
        if (winners == null) {
            fail("Number of winners must be a whole number of 1 or more")
            return
        }
        val capacity: Int? = if (_capacityText.isBlank()) null else {
            _capacityText.toIntOrNull() ?: run {
                fail("Capacity must be a whole number, or empty for no limit")
                return
            }
        }
        val regStart = _registrationStart
        val regEnd = _registrationEnd
        val bookStart = _bookingStart
        val bookEnd = _bookingEnd
        val stayStart = _stayStart
        val stayEnd = _stayEnd
        if (regStart == null || regEnd == null || bookStart == null ||
            bookEnd == null || stayStart == null || stayEnd == null
        ) {
            fail("Select registration, booking and stay periods")
            return
        }

        _isSaving = true
        _error = null
        try {
            repo.updateLottery(
                lotteryId = lotteryId,
                campsiteIds = _selectedCampsiteIds,
                regStart = regStart, regEnd = regEnd,
                bookStart = bookStart, bookEnd = bookEnd,
                start = stayStart, end = stayEnd,
                numWinners = winners,
                waitlistCapacity = capacity
            ) { ok ->
                _isSaving = false
                if (ok) _saved = true else _error = "Could not save lottery"
            }
        } catch (e: IllegalArgumentException) {
            fail(e.message ?: "Invalid input")
        }
    }

    private fun fail(message: String) {
        _error = message
        _isSaving = false
    }
}