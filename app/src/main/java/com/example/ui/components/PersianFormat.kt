package com.example.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun Long.toPersianDigits(): String = toString().toPersianDigits()

fun String.toPersianDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(persianDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.formatPersianCompact(): String {
    return when {
        this >= 1_000_000 -> String.format(Locale.US, "%.1fM", this / 1_000_000f).toPersianDigits()
        this >= 10_000 -> "${this / 1000}K".toPersianDigits()
        else -> String.format(Locale.US, "%,d", this).replace(",", "٬").toPersianDigits()
    }
}

fun currentTimePersian(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.US)
    return sdf.format(Date()).toPersianDigits()
}

fun todayDayKey(): Long {
    return System.currentTimeMillis() / (1000L * 60L * 60L * 24L)
}
