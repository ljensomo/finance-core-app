package com.financecore.app.ui.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Centralized display-only currency formatter for the app UI.
 *
 * Keeps presentation formatting (₱ symbol, thousand separators, 2 decimal places)
 * strictly separate from raw numeric Double/BigDecimal values used in calculations,
 * Room SQLite persistence, and LAN sync payloads.
 */
object CurrencyFormatter {
    const val CURRENCY_SYMBOL: String = "₱"
    const val CURRENCY_CODE: String = "PHP"

    private val decimalSymbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }

    private val amountPattern = ThreadLocal.withInitial {
        DecimalFormat("#,##0.00", decimalSymbols).apply {
            roundingMode = RoundingMode.HALF_UP
            isGroupingUsed = true
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    /** Formats a numeric amount as PHP currency, e.g. `₱1,234.50` or `-₱1,234.50`. */
    fun format(amount: Double): String {
        if (!amount.isFinite()) return "${CURRENCY_SYMBOL}0.00"
        return format(BigDecimal.valueOf(amount))
    }

    /** Formats a [BigDecimal] amount as PHP currency, e.g. `₱1,234.50` or `-₱1,234.50`. */
    fun format(amount: BigDecimal): String {
        val scaled = amount.setScale(2, RoundingMode.HALF_UP)
        val cmp = scaled.compareTo(BigDecimal.ZERO)
        val absFormatted = amountPattern.get()!!.format(scaled.abs())
        return if (cmp < 0) "-$CURRENCY_SYMBOL$absFormatted" else "$CURRENCY_SYMBOL$absFormatted"
    }

    /**
     * Formats an amount with an explicit income/expense sign, e.g. `+₱1,234.50` or `-₱1,234.50`.
     */
    fun formatSigned(amount: Double, isPositive: Boolean): String {
        if (!amount.isFinite()) return "${CURRENCY_SYMBOL}0.00"
        val absScaled = BigDecimal.valueOf(amount).abs().setScale(2, RoundingMode.HALF_UP)
        val absFormatted = amountPattern.get()!!.format(absScaled)
        if (absScaled.compareTo(BigDecimal.ZERO) == 0) {
            return "$CURRENCY_SYMBOL$absFormatted"
        }
        val sign = if (isPositive) "+" else "-"
        return "$sign$CURRENCY_SYMBOL$absFormatted"
    }

    /** Formats a plain editable decimal string without currency symbol or commas, e.g. `1234.50`. */
    fun formatEditable(amount: Double): String {
        if (!amount.isFinite()) return ""
        return BigDecimal.valueOf(amount)
            .setScale(2, RoundingMode.HALF_UP)
            .toPlainString()
    }

    /**
     * Parses user-typed monetary input into a raw [Double], tolerating commas,
     * surrounding whitespace, or a pasted currency symbol.
     */
    fun parseInput(raw: String): Double? {
        val cleaned = raw
            .trim()
            .replace(CURRENCY_SYMBOL, "")
            .replace(CURRENCY_CODE, "", ignoreCase = true)
            .replace(",", "")
            .replace(" ", "")
        return cleaned.toDoubleOrNull()?.takeIf { it.isFinite() }
    }
}
