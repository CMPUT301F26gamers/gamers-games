package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Validates the name, email, and optional phone number entered on the profile screen.
 */
class ProfileValidator {

    /**
     * Checks that the name contains non-whitespace text.
     *
     * @param name The entered name
     * @return True if the name is not blank
     */
    fun isValidName(name: String): Boolean {
        return name.isNotBlank()
    }

    /**
     * Checks the email's basic format after trimming surrounding whitespace.
     * Requires one @, non-empty user and domain parts, and a domain suffix of at least two characters.
     *
     * @param email The entered email address
     * @return True if the address passes the format checks
     */
    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.contains(" ")) {
            return false
        }

        val parts = trimmed.split("@")
        if (parts.size != 2) {
            return false
        }

        val user = parts[0]
        val domain = parts[1]
        if (user.isEmpty() || domain.isEmpty()) {
            return false
        }
        if (!domain.contains(".") || domain.startsWith(".")) {
            return false
        }

        return domain.substringAfterLast(".").length >= 2
    }

    /**
     * Accepts an empty phone number or 10 to 15 digits with common formatting characters.
     * A plus sign is allowed only at the start.
     *
     * @param phone The entered phone number
     * @return True if the phone number is valid
     */
    fun isValidPhone(phone: String): Boolean {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) {
            return true
        }

        var digits = 0
        for (i in trimmed.indices) {
            val char = trimmed[i]
            if (char.isDigit()) {
                digits += 1
            } else if (char == '+' && i == 0) {
                continue
            } else if (!"-() ".contains(char)) {
                return false
            }
        }

        return digits in 10..15
    }
}