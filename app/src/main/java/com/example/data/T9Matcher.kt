package com.example.data

object T9Matcher {
    private val charToDigit: Map<Char, Char> = buildMap {
        // Latin + Cyrillic T9 standard mapping
        "abcабвг".forEach { put(it, '2') }
        "defдежз".forEach { put(it, '3') }
        "ghiийкл".forEach { put(it, '4') }
        "jklмноп".forEach { put(it, '5') }
        "mnoрсту".forEach { put(it, '6') }
        "pqrsфхцч".forEach { put(it, '7') }
        "tuvшщъы".forEach { put(it, '8') }
        "wxyzьэюя".forEach { put(it, '9') }
        // Handle German umlauts and accented letters
        "äàáâãå".forEach { put(it, '2') }
        "ëèéê".forEach { put(it, '3') }
        "ïìíî".forEach { put(it, '4') }
        "öòóôõ".forEach { put(it, '6') }
        "üùúû".forEach { put(it, '8') }
        put('ß', '7')
        put('ё', '3')
    }

    fun textToDigits(input: String): String = buildString {
        input.lowercase().forEach { ch ->
            when {
                ch.isDigit() -> append(ch)
                else -> charToDigit[ch]?.let { append(it) }
            }
        }
    }

    fun digitsOnly(phone: String): String =
        phone.filter { it.isDigit() }

    fun matches(query: String, name: String, phone: String): Boolean {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return true
        val lowerQuery = trimmed.lowercase()
        val queryDigits = digitsOnly(trimmed)

        if (name.lowercase().contains(lowerQuery)) return true
        if (phone.lowercase().contains(lowerQuery)) return true
        if (queryDigits.isNotEmpty()) {
            if (digitsOnly(phone).contains(queryDigits)) return true
            val nameT9 = textToDigits(name)
            if (nameT9.contains(queryDigits)) return true
            // Also check word initials/starts
            val parts = name.split(' ', '-', '_')
            if (parts.any { textToDigits(it).startsWith(queryDigits) }) return true
        }
        return false
    }

    fun detectSpamCategory(
        phone: String,
        rules: List<BlockedRuleItem>,
        autoLabel: Boolean,
        blockHidden: Boolean
    ): SpamCategory {
        val normalized = phone.trim()
        if (blockHidden && (normalized.isEmpty() || normalized.equals("hidden", true) || normalized.contains("скрыт", true))) {
            return SpamCategory.HIDDEN
        }
        val clean = digitsOnly(normalized)
        for (rule in rules) {
            val ruleClean = digitsOnly(rule.pattern)
            if (ruleClean.isNotEmpty() && clean.startsWith(ruleClean)) return rule.category
            if (rule.pattern.isNotBlank() && normalized.contains(rule.pattern, ignoreCase = true)) {
                return rule.category
            }
        }
        if (!autoLabel) return SpamCategory.NONE
        return when {
            clean.startsWith("8800") || clean.startsWith("749500") || clean.startsWith("749900") -> SpamCategory.ADS
            clean.startsWith("749599") || clean.startsWith("900") || clean.startsWith("7800555") -> SpamCategory.BANK
            clean.startsWith("799900") || clean.startsWith("790100") || clean.endsWith("6666") -> SpamCategory.SPAM
            else -> SpamCategory.NONE
        }
    }
}
