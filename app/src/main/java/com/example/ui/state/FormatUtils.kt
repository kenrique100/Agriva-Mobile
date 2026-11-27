package com.example.ui.state

import java.text.NumberFormat
import java.util.Locale

fun formatFullCurrency(amount: Long, currency: String = "XAF"): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
    return "$currency $formatted"
}

fun formatCompactCurrency(amount: Long, currency: String = "XAF"): String {
    val absAmount = kotlin.math.abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
        absAmount >= 1_000_000 -> {
            val m = absAmount / 1_000_000.0
            "$sign$currency ${String.format(Locale.US, "%.2fM", m)}"
        }
        absAmount >= 1_000 -> {
            val k = (absAmount / 1_000.0)
            if (k % 1.0 == 0.0) {
                "$sign$currency ${k.toInt()}K"
            } else {
                "$sign$currency ${String.format(Locale.US, "%.0fK", k)}"
            }
        }
        else -> "$sign$currency $absAmount"
    }
}

fun formatIntComma(value: Int): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)
