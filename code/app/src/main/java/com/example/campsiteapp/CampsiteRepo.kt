package com.example.campsiteapp

import java.util.Date

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Contract for accessing campsites and applying search filters.
 * Used by campsite screens with either the Firestore repository or an in-memory implementation.
 *
 * @property campsites Campsites matching the current filters
 * @property searchQuery Text used to match campsite names
 * @property minGuests Minimum supported number of guests
 * @property selectedLocation Location filter
 * @property selectedDate Date filter
 */
interface CampsiteRepo {
    val campsites: List<Campsite>
    var searchQuery: String
    var minGuests: Int
    var selectedLocation: String
    var selectedDate: Date

    /**
     * Adds a campsite to the repository.
     *
     * @param campsite The campsite to store
     */
    fun addCampsite(campsite: Campsite)
    /**
     * Removes a campsite from the repository.
     *
     * @param campsite The campsite to remove
     */
    fun removeCampsite(campsite: Campsite)
    /**
     * Gets the campsites belonging to an owner.
     *
     * @param ownerId The owner's user ID
     * @return The owner's campsites
     */
    fun getCampsitesByOwner(ownerId: String): List<Campsite>
}