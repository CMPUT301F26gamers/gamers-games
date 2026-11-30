package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Validates campsite form input and converts comma-separated tags into a list.
 */
class CampsiteValidator {

    /**
     * Checks that the campsite name contains non-whitespace text.
     *
     * @param name The entered name
     * @return True if the name is not blank
     */
    fun isValidName(name: String): Boolean {
        return name.isNotBlank()
    }

    /**
     * Checks that the location contains non-whitespace text.
     *
     * @param location The entered location
     * @return True if the location is not blank
     */
    fun isValidLocation(location: String): Boolean {
        return location.isNotBlank()
    }

    /**
     * Checks that the guest limit is a whole number of at least one.
     *
     * @param maxGuests The entered guest limit
     * @return True if the guest limit is valid
     */
    fun isValidMaxGuests(maxGuests: String): Boolean {
        val number = maxGuests.trim().toIntOrNull() ?: return false
        return number >= 1
    }

    /**
     * Splits comma-separated tags, trims whitespace, and removes empty or duplicate entries.
     * Duplicates are compared without regard to case.
     *
     * @param tags The entered tags
     * @return Unique non-empty tags
     */
    fun parseTags(tags: String): List<String> {
        return tags.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    /**
     * Accepts an empty price or a finite, non-negative number.
     *
     * @param price The entered daily price
     * @return True if the price is valid
     */
    fun isValidPrice(price: String): Boolean {
        if (price.isBlank()) return true
        val n = price.trim().toDoubleOrNull() ?: return false
        return n.isFinite() && n >= 0.0
    }
}