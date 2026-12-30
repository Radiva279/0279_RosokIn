package com.example.rosokin.utils

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object DateTimeUtils {
    private val idLocale = Locale.forLanguageTag("id-ID")
    private val wibZone = TimeZone.getTimeZone("Asia/Jakarta")

    fun formatToWib(rawDate: String?): String {
        val clean = rawDate?.trim().orEmpty()
        if (clean.isEmpty()) return "-"

        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" to true,
            "yyyy-MM-dd'T'HH:mm:ss'Z'" to true,
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX" to false,
            "yyyy-MM-dd'T'HH:mm:ssXXX" to false,
            "yyyy-MM-dd HH:mm:ss" to false,
            "yyyy-MM-dd" to false
        )

        for ((pattern, isUtc) in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    if (isUtc) timeZone = TimeZone.getTimeZone("UTC")
                    isLenient = false
                }
                val parsed = parser.parse(clean) ?: continue
                val outPattern = if (pattern == "yyyy-MM-dd") {
                    "dd MMM yyyy"
                } else {
                    "dd MMM yyyy • HH:mm 'WIB'"
                }
                return SimpleDateFormat(outPattern, idLocale).apply {
                    timeZone = wibZone
                }.format(parsed)
            } catch (_: Exception) {
            }
        }
        return clean.take(16).replace("T", " ")
    }
}