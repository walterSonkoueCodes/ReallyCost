package net.trivialapps.reallycost.core.format

fun parseDoubleFlexible(input: String): Double? {
    val s = input.trim()
        .replace(" ", "")
        .replace(",", ".")
    if (s.isBlank()) return null
    return s.toDoubleOrNull()
}

fun parseIntFlexible(input: String): Int? {
    val s = input.trim().replace(" ", "")
    if (s.isBlank()) return null
    return s.toIntOrNull()
}