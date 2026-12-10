package com.aetherbyte.kaban.core.format

object NameFormatter {
    fun firstName(name: String?): String? {
        if (name == null) return null
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        return trimmed.split("\\s+".toRegex()).firstOrNull()
    }
}
