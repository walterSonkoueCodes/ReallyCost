package net.trivialapps.reallycost.core.format

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.round

fun formatCurrency(value: Double, locale: Locale = Locale.getDefault()): String {
    val nf = NumberFormat.getCurrencyInstance(locale)
    return nf.format(round(value * 100.0) / 100.0)
}

fun formatPercent(value: Double): String {
    val rounded = round(value * 100.0) / 100.0
    return "$rounded%"
}