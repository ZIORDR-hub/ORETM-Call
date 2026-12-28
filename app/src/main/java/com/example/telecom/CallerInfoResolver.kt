package com.example.telecom

import com.example.data.SpamCategory
import com.example.data.T9Matcher
import java.util.Calendar

enum class CallerTrustStatus(val ruLabel: String) {
    TRUSTED("Надёжный контакт"),
    ORGANIZATION("Организация"),
    SPAM_WARNING("Подозрение на спам")
}

data class CallerIdProfile(
    val regionCarrier: String,
    val status: CallerTrustStatus
)

object CallerInfoResolver {
    fun resolve(
        name: String,
        phone: String,
        spamCategory: SpamCategory,
        isKnownContact: Boolean,
        useStudioAvatar: Boolean
    ): CallerIdProfile {
        val clean = phone.trim()
        val digits = T9Matcher.digitsOnly(clean)
        val regionCarrier = when {
            clean.equals("Hidden", ignoreCase = true) || digits.isEmpty() -> "Скрытый номер • Неопределено"
            clean.contains("0000 0000") || name.contains("ZIORDR", ignoreCase = true) -> "Германия • ORETM Test Line"
            clean.startsWith("+49") || digits.startsWith("49") -> "Германия • Мобильная сеть DE"
            clean.startsWith("+77") || (digits.startsWith("77") && digits.length == 11) -> "Казахстан • Мобильная сеть KZ"
            clean.startsWith("+79") || (digits.startsWith("79") && digits.length == 11) -> "Россия • Мобильная сеть"
            clean.startsWith("+7495") || clean.startsWith("+7499") -> "Россия • Москва"
            clean.startsWith("+7812") -> "Россия • Санкт-Петербург"
            clean.startsWith("+7800") || digits.startsWith("8800") -> "Россия • Горячая линия"
            clean.startsWith("+7") || (digits.startsWith("8") && digits.length == 11) -> "Россия / СНГ • Оператор"
            clean.startsWith("+380") -> "Украина • Мобильная сеть UA"
            clean.startsWith("+375") -> "Беларусь • Мобильная сеть BY"
            clean.startsWith("+44") -> "Великобритания • UK Carrier"
            clean.startsWith("+1") -> "США / Канада • North America"
            clean.startsWith("+33") -> "Франция • FR Carrier"
            clean.startsWith("+34") -> "Испания • ES Carrier"
            clean.startsWith("+39") -> "Италия • IT Carrier"
            clean.startsWith("+90") -> "Турция • TR Carrier"
            clean.startsWith("+60") -> "Малайзия • MY Carrier"
            clean.startsWith("+86") -> "Китай • CN Carrier"
            clean.startsWith("+81") -> "Япония • JP Carrier"
            digits.length in 3..6 -> "Короткий сервисный номер"
            else -> "Международный вызов"
        }

        val status = when {
            spamCategory != SpamCategory.NONE -> CallerTrustStatus.SPAM_WARNING
            useStudioAvatar || clean.startsWith("+7800") || digits.startsWith("8800") || digits.length in 3..6 ->
                CallerTrustStatus.ORGANIZATION
            isKnownContact -> CallerTrustStatus.TRUSTED
            else -> CallerTrustStatus.ORGANIZATION
        }

        return CallerIdProfile(regionCarrier = regionCarrier, status = status)
    }

    fun isWithinQuietHours(startHour: Int, endHour: Int, currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): Boolean {
        if (startHour == endHour) return false
        return if (startHour < endHour) {
            currentHour in startHour until endHour
        } else {
            currentHour >= startHour || currentHour < endHour
        }
    }
}
