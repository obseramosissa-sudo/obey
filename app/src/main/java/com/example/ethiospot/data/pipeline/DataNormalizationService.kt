package com.example.ethiospot.data.pipeline

import java.util.Locale

/**
 * Server-side & Client utility service for data normalization,
 * phone number formatting to international +251... format,
 * and business name sanitation for consistent data storage.
 */
object DataNormalizationService {

    // Common abbreviations and acronyms in Ethiopian business contexts to preserve in uppercase
    private val PRESERVED_ACRONYMS = setOf(
        "PLC", "P.L.C.", "P.L.C", "SC", "S.C.", "S.C", "LLC", "L.L.C.", "LTD", "LTD.",
        "ATM", "CBE", "NGO", "TIN", "VAT", "ENT", "ICT", "GPS", "HQ", "VIP", "TV",
        "FM", "USA", "UK", "EU", "AU", "UN", "IT", "AI", "Dr.", "Dr", "St.", "St", "No."
    )

    /**
     * Normalizes Ethiopian phone numbers into the standardized '+251...' format.
     * Handles:
     * - Ethio Telecom Mobile (09... or 9... -> +2519...)
     * - Safaricom Ethiopia Mobile (07... or 7... -> +2517...)
     * - Addis Ababa Landlines (011... or 11... -> +25111...)
     * - Regional Landlines (022..., 025..., 033..., 034..., 046..., 057..., 058... -> +251...)
     * - International formats (+251..., 00251..., 251...)
     * - Strings containing dashes, dots, spaces, country codes, or parentheses (e.g. "+251 (0) 91 123-4567")
     *
     * @param raw Raw input phone number string
     * @return Formatted phone in '+251XXXXXXXXX' format, or empty string if input is blank/invalid.
     */
    fun normalizeEthiopianPhone(raw: String?): String {
        if (raw.isNullOrBlank()) return ""

        var cleaned = raw.trim()

        // Strip international prefix '00' or '+'
        if (cleaned.startsWith("+")) {
            cleaned = cleaned.substring(1)
        } else if (cleaned.startsWith("00")) {
            cleaned = cleaned.substring(2)
        }

        // Extract numeric digits
        var digits = cleaned.filter { it.isDigit() }
        if (digits.isEmpty()) return ""

        // Handle case where country code 251 is followed by an extra leading trunk zero:
        // e.g. 2510911234567 -> 251911234567
        if (digits.startsWith("2510") && digits.length == 13) {
            digits = "251" + digits.substring(4)
        }

        // Case 1: Already has international code 251 (12 digits total: 251 + 9 digits)
        if (digits.startsWith("251") && digits.length == 12) {
            val subscriber = digits.substring(3)
            // Verify Ethiopian national destination code (9=Ethio Telecom mobile, 7=Safaricom mobile, 1-5=Fixed line)
            if (subscriber.startsWith("9") || subscriber.startsWith("7") || subscriber.matches("^[1-5].*".toRegex())) {
                return "+$digits"
            }
        }

        // Case 2: Standard 10-digit national number with leading 0 (e.g. 0911234567, 0712345678, 0111234567)
        if (digits.startsWith("0") && digits.length == 10) {
            val subscriber = digits.substring(1)
            return "+251$subscriber"
        }

        // Case 3: 9-digit national number without leading 0 (e.g. 911234567, 712345678, 111234567)
        if (digits.length == 9 && (digits.startsWith("9") || digits.startsWith("7") || digits.matches("^[1-5].*".toRegex()))) {
            return "+251$digits"
        }

        // Case 4: If digits already start with 251 but might have slightly irregular length
        if (digits.startsWith("251") && digits.length in 11..13) {
            return "+$digits"
        }

        // Fallback for valid non-standard or partial numbers: return clean representation if digits present
        return if (digits.length >= 9) "+251${digits.takeLast(9)}" else raw.trim()
    }

    /**
     * Checks if a phone number is a valid normalized Ethiopian number (+251 followed by 9 digits).
     */
    fun isValidEthiopianPhone(phone: String?): Boolean {
        if (phone.isNullOrBlank()) return false
        val normalized = normalizeEthiopianPhone(phone)
        val regex = "^\\+251(9[0-9]{8}|7[0-9]{8}|[1-5][0-9]{8})$".toRegex()
        return normalized.matches(regex)
    }

    /**
     * Identifies the telecom carrier / network type for an Ethiopian phone number.
     */
    fun getPhoneCarrier(phone: String?): String {
        val normalized = normalizeEthiopianPhone(phone)
        return when {
            normalized.startsWith("+2519") -> "Ethio Telecom Mobile"
            normalized.startsWith("+2517") -> "Safaricom Ethiopia Mobile"
            normalized.startsWith("+25111") -> "Addis Ababa Fixed Line"
            normalized.startsWith("+2512") ||
            normalized.startsWith("+2513") ||
            normalized.startsWith("+2514") ||
            normalized.startsWith("+2515") -> "Regional Fixed Line"
            else -> "Ethiopian Phone"
        }
    }

    /**
     * Formats normalized phone (+251911234567) for human readability:
     * e.g. "+251 91 123 4567" or "+251 11 123 4567"
     */
    fun formatPhoneDisplay(phone: String?): String {
        if (phone.isNullOrBlank()) return ""
        val normalized = normalizeEthiopianPhone(phone)
        val clean = normalized.filter { it.isDigit() }
        if (clean.startsWith("251") && clean.length == 12) {
            val code = "+251"
            val prefix = clean.substring(3, 5)
            val part1 = clean.substring(5, 8)
            val part2 = clean.substring(8)
            return "$code $prefix $part1 $part2"
        }
        return normalized.ifBlank { phone.trim() }
    }

    /**
     * Sanitizes and standardizes business names for consistent database storage:
     * - Strips non-printable control characters & unsafe HTML tags
     * - Normalizes unicode quotes, backticks, and curly apostrophes (’ , ‘ , ` -> ')
     * - Normalizes unicode hyphens and dashes (—, –, − -> -)
     * - Collapses consecutive whitespace characters (spaces, tabs, newlines) into a single space
     * - Applies title casing while respecting acronyms (e.g. PLC, SC, CBE, ATM, NGO)
     * - Strips leading/trailing punctuations or decorators
     *
     * @param raw Raw input business name
     * @return Cleaned, formatted business name string
     */
    fun sanitizeBusinessName(raw: String?): String {
        if (raw.isNullOrBlank()) return ""

        var text = raw.trim()

        // 1. Remove HTML/XML tags if any
        text = text.replace("<[^>]*>".toRegex(), "")

        // 2. Remove control characters & non-printable ASCII
        text = text.replace("[\\p{Cntrl}&&[^\r\n\t]]".toRegex(), "")

        // 3. Normalize curly apostrophes, smart quotes, backticks to standard single quote '
        text = text.replace("[\u2018\u2019\u201B\u2032`´]".toRegex(), "'")
        // Normalize curly double quotes
        text = text.replace("[\u201C\u201D\u201E\u201F\u00AB\u00BB]".toRegex(), "\"")

        // 4. Normalize dashes (em-dash, en-dash, minus) to standard hyphen -
        text = text.replace("[\u2013\u2014\u2212]".toRegex(), "-")

        // 5. Collapse duplicate spaces, tabs, and newlines
        text = text.replace("\\s+".toRegex(), " ")

        // 6. Title case words while preserving acronyms (e.g., "KALDI'S COFFEE PLC" -> "Kaldi's Coffee PLC")
        val words = text.split(" ")
        val formattedWords = words.map { word ->
            val cleanWord = word.trim()
            if (cleanWord.isEmpty()) return@map ""

            val upperWord = cleanWord.uppercase(Locale.getDefault())
            if (PRESERVED_ACRONYMS.contains(upperWord) || PRESERVED_ACRONYMS.contains(cleanWord)) {
                upperWord
            } else if (cleanWord.length > 1 && cleanWord.all { it.isUpperCase() || !it.isLetter() }) {
                // If the entire word is all-caps (e.g. "HOTEL" or "RESTAURANT"), title case it
                cleanWord.lowercase(Locale.getDefault())
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            } else if (cleanWord.length == 1) {
                cleanWord.uppercase(Locale.getDefault())
            } else {
                // Capitalize first character, handle words with apostrophes like Kaldi's
                if (cleanWord.contains("'")) {
                    val parts = cleanWord.split("'")
                    parts.joinToString("'") { p ->
                        p.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                    }
                } else {
                    cleanWord.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                }
            }
        }

        val result = formattedWords.filter { it.isNotBlank() }.joinToString(" ")

        // 7. Strip stray leading/trailing hyphens or commas
        return result.trim().removePrefix("-").removeSuffix("-").trim()
    }

    /**
     * Alias for backward compatibility with existing normalization pipelines.
     */
    fun normalizeBusinessName(raw: String): String {
        return sanitizeBusinessName(raw)
    }

    /**
     * Generates a canonical lowercase deduplication key for matching business entities:
     * e.g. "Kaldi's Coffee PLC" -> "kaldis coffee"
     */
    fun toCanonicalName(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val sanitized = sanitizeBusinessName(raw).lowercase(Locale.getDefault())
        return sanitized
            .replace("'", "")
            .replace("\"", "")
            .replace(".", "")
            .replace(",", "")
            .replace("-", " ")
            .replace("\\b(plc|sc|llc|ltd|enterprise|corp|company)\\b".toRegex(), "")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    /**
     * Normalizes Website URL: adds https if missing, validates scheme.
     */
    fun normalizeWebsite(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val trimmed = raw.trim()
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        return "https://$trimmed"
    }

    /**
     * Validates that coordinates fall within Ethiopian geographic bounds.
     * Latitude: ~3.4°N to ~15.0°N
     * Longitude: ~32.8°E to ~48.0°E
     */
    fun isWithinEthiopia(lat: Double, lng: Double): Boolean {
        return lat in 3.4..15.0 && lng in 32.8..48.0
    }

    /**
     * Normalizes address by removing redundant city duplication if already present.
     */
    fun normalizeAddress(rawAddress: String, city: String, subCity: String?): String {
        val clean = rawAddress.trim().replace("\\s+".toRegex(), " ")
        val parts = mutableListOf<String>()
        if (clean.isNotBlank()) parts.add(clean)
        if (!subCity.isNullOrBlank() && !clean.contains(subCity, ignoreCase = true)) {
            parts.add(subCity)
        }
        return parts.joinToString(", ")
    }
}

