package com.example.domain.calc

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberParser {
    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                '٫', ',' -> if (ch == '٫') sb.append('.') // ignore thousand-separator commas
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    fun parseDoubleOrNull(input: String): Double? {
        val normalized = normalizeDigits(input)
        if (normalized.isEmpty()) return null
        return normalized.toDoubleOrNull()
    }

    /**
     * Returns null when the field is left blank, Double.NaN when non-blank text is not a valid number,
     * or the parsed Double otherwise.
     */
    fun parseOptionalDouble(input: String): Double? {
        val normalized = normalizeDigits(input)
        if (normalized.isEmpty()) return null
        return normalized.toDoubleOrNull() ?: Double.NaN
    }

    fun parseIntOrNull(input: String): Int? {
        val normalized = normalizeDigits(input)
        if (normalized.isEmpty()) return null
        return normalized.toIntOrNull()
    }
}

object NumberFormatter {
    private val decimalSymbols = DecimalFormatSymbols(Locale.US)
    private val twoDecimalFormat = DecimalFormat("#,##0.00", decimalSymbols)
    private val flexibleFormat = DecimalFormat("#,##0.##", decimalSymbols)
    private val integerFormat = DecimalFormat("#,##0", decimalSymbols)

    fun formatDecimal(value: Double, fixedTwoDecimals: Boolean = false): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        return if (fixedTwoDecimals) twoDecimalFormat.format(safe) else flexibleFormat.format(safe)
    }

    fun formatInteger(value: Int): String = integerFormat.format(value)

    fun formatCurrency(value: Double): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        return if (safe % 1.0 == 0.0) {
            integerFormat.format(safe.toLong())
        } else {
            twoDecimalFormat.format(safe)
        }
    }
}
