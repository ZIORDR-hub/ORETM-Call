package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class ImportedBackupData(
    val contacts: List<Pair<String, String>>,
    val blockedRules: List<Triple<String, String, SpamCategory>>
)

object DataTransferHelper {

    fun buildVcf(contacts: List<ContactItem>): String {
        val sb = StringBuilder()
        contacts.forEach { contact ->
            val safeName = contact.name.replace("\n", " ").replace("\r", " ").trim()
            val safePhone = contact.phone.trim()
            if (safeName.isNotEmpty() && safePhone.isNotEmpty()) {
                sb.appendLine("BEGIN:VCARD")
                sb.appendLine("VERSION:3.0")
                sb.appendLine("FN:$safeName")
                sb.appendLine("TEL;TYPE=CELL:$safePhone")
                if (contact.subtitle.isNotBlank()) {
                    sb.appendLine("NOTE:${contact.subtitle.replace("\n", " ").trim()}")
                }
                sb.appendLine("END:VCARD")
            }
        }
        return sb.toString()
    }

    fun parseVcf(raw: String): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        val blocks = raw.split(Regex("(?i)BEGIN:VCARD"))
        for (block in blocks) {
            if (!block.contains("END:VCARD", ignoreCase = true)) continue
            var name = ""
            var phone = ""
            block.lines().forEach { line ->
                val trimmed = line.trim()
                when {
                    trimmed.startsWith("FN:", ignoreCase = true) -> {
                        name = trimmed.substringAfter(":").trim()
                    }
                    trimmed.startsWith("N:", ignoreCase = true) && name.isBlank() -> {
                        name = trimmed.substringAfter(":")
                            .split(";")
                            .filter { it.isNotBlank() }
                            .reversed()
                            .joinToString(" ")
                            .trim()
                    }
                    trimmed.startsWith("TEL", ignoreCase = true) && trimmed.contains(":") && phone.isBlank() -> {
                        phone = trimmed.substringAfter(":").trim()
                    }
                }
            }
            if (phone.isNotBlank()) {
                result.add(name.ifBlank { phone } to phone)
            }
        }
        return result
    }

    fun buildBackupJson(
        settings: DialerSettings,
        contacts: List<ContactItem>,
        blockedRules: List<BlockedRuleItem>,
        callLogs: List<CallLogItem>
    ): String {
        val root = JSONObject().apply {
            put("app", "ORETM Call")
            put("studio", "ZIORDR Studio")
            put("version", 2)
            put("exportedAt", System.currentTimeMillis())
            put("myPhone", settings.myPhoneNumber)
            put("contacts", JSONArray().apply {
                contacts.forEach {
                    put(
                        JSONObject()
                            .put("name", it.name)
                            .put("phone", it.phone)
                            .put("subtitle", it.subtitle)
                            .put("favorite", it.isFavorite)
                    )
                }
            })
            put("blacklist", JSONArray().apply {
                blockedRules.forEach {
                    put(
                        JSONObject()
                            .put("pattern", it.pattern)
                            .put("label", it.label)
                            .put("category", it.category.name)
                    )
                }
            })
            put("callLogs", JSONArray().apply {
                callLogs.take(150).forEach {
                    put(
                        JSONObject()
                            .put("name", it.name)
                            .put("phone", it.phone)
                            .put("type", it.callType.name)
                            .put("duration", it.durationSec)
                    )
                }
            })
        }
        return root.toString(2)
    }

    fun parseBackupJson(raw: String): ImportedBackupData {
        val contacts = mutableListOf<Pair<String, String>>()
        val rules = mutableListOf<Triple<String, String, SpamCategory>>()
        runCatching {
            val root = JSONObject(raw)
            val cArr = root.optJSONArray("contacts")
            if (cArr != null) {
                for (i in 0 until cArr.length()) {
                    val obj = cArr.optJSONObject(i) ?: continue
                    val phone = obj.optString("phone").trim()
                    val name = obj.optString("name").trim().ifBlank { phone }
                    if (phone.isNotBlank()) contacts.add(name to phone)
                }
            }
            val bArr = root.optJSONArray("blacklist")
            if (bArr != null) {
                for (i in 0 until bArr.length()) {
                    val obj = bArr.optJSONObject(i) ?: continue
                    val pattern = obj.optString("pattern").trim()
                    val label = obj.optString("label").trim().ifBlank { "Спам" }
                    val catName = obj.optString("category", SpamCategory.SPAM.name)
                    val category = runCatching { SpamCategory.valueOf(catName) }.getOrDefault(SpamCategory.SPAM)
                    if (pattern.isNotBlank()) rules.add(Triple(pattern, label, category))
                }
            }
        }
        return ImportedBackupData(contacts = contacts, blockedRules = rules)
    }
}
