package com.example.ternakku.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val IndonesiaLocale: Locale = Locale.forLanguageTag("id-ID")

private val IndonesiaNumberSymbols: DecimalFormatSymbols = DecimalFormatSymbols(IndonesiaLocale).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
}

private val DateDisplayFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", IndonesiaLocale)

private val TimestampDisplayFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", IndonesiaLocale)

fun rupiah(amount: Long): String {
    val prefix = if (amount < 0) "-Rp " else "Rp "
    val absValue = BigDecimal.valueOf(amount).abs()
    val formatter = DecimalFormat("#,##0", IndonesiaNumberSymbols)
    return prefix + formatter.format(absValue)
}

fun rupiahCompact(amount: Long): String {
    val prefix = if (amount < 0) "-Rp " else "Rp "
    val absValue = BigDecimal.valueOf(amount).abs()
    val (divisor, suffix) = when {
        absValue >= BigDecimal.valueOf(1_000_000_000L) -> 1_000_000_000L to "M"
        absValue >= BigDecimal.valueOf(1_000_000L) -> 1_000_000L to "jt"
        absValue >= BigDecimal.valueOf(1_000L) -> 1_000L to "rb"
        else -> return rupiah(amount)
    }
    val scaled = absValue.divide(BigDecimal.valueOf(divisor), 1, RoundingMode.HALF_UP)
    val formatter = DecimalFormat("#,##0.#", IndonesiaNumberSymbols)
    return "$prefix${formatter.format(scaled)} $suffix"
}

fun parseDate(raw: String?): LocalDate? {
    if (raw.isNullOrBlank()) return null
    val trimmed = raw.trim()

    try {
        return LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (_: DateTimeParseException) {
    }

    try {
        return OffsetDateTime.parse(trimmed).toLocalDate()
    } catch (_: DateTimeParseException) {
    }

    try {
        return Instant.parse(trimmed).atZone(ZoneId.systemDefault()).toLocalDate()
    } catch (_: DateTimeParseException) {
    }

    if (trimmed.length >= 10) {
        try {
            return LocalDate.parse(trimmed.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: DateTimeParseException) {
        }
    }

    return null
}

fun formatDate(iso: String?): String {
    val date = parseDate(iso) ?: return "-"
    return formatDate(date)
}

fun formatDate(date: LocalDate): String = date.format(DateDisplayFormatter)

fun formatTimestamp(iso: String?, zoneId: ZoneId = ZoneId.systemDefault()): String {
    if (iso.isNullOrBlank()) return "-"
    val trimmed = iso.trim()
    val zoned = parseZonedDateTime(trimmed, zoneId) ?: return "-"
    return zoned.withZoneSameInstant(zoneId).format(TimestampDisplayFormatter)
}

private fun parseZonedDateTime(raw: String, fallbackZone: ZoneId): ZonedDateTime? {
    try {
        return Instant.parse(raw).atZone(fallbackZone)
    } catch (_: DateTimeParseException) {
    }

    try {
        return OffsetDateTime.parse(raw).toZonedDateTime()
    } catch (_: DateTimeParseException) {
    }

    try {
        return ZonedDateTime.parse(raw)
    } catch (_: DateTimeParseException) {
    }

    try {
        return LocalDateTime.parse(raw).atZone(fallbackZone)
    } catch (_: DateTimeParseException) {
    }

    return null
}

fun umur(iso: String?, today: LocalDate = LocalDate.now()): String {
    val lahir = parseDate(iso) ?: return "-"
    if (lahir.isAfter(today)) return "-"
    val period = Period.between(lahir, today)
    return when {
        period.years > 0 && period.months > 0 -> "${period.years} th ${period.months} bln"
        period.years > 0 -> "${period.years} th"
        period.months > 0 -> "${period.months} bln"
        else -> "${period.days} hari"
    }
}
