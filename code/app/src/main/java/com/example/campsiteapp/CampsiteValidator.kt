package com.example.campsiteapp

class CampsiteValidator {

    fun isValidName(name: String): Boolean {
        return name.isNotBlank()
    }

    fun isValidLocation(location: String): Boolean {
        return location.isNotBlank()
    }

    fun isValidMaxGuests(maxGuests: String): Boolean {
        val number = maxGuests.trim().toIntOrNull() ?: return false
        return number >= 1
    }

    fun parseTags(tags: String): List<String> {
        return tags.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    fun isValidPrice(price: String): Boolean {
        if (price.isBlank()) return true
        val n = price.trim().toDoubleOrNull() ?: return false
        return n.isFinite() && n >= 0.0
    }
}
