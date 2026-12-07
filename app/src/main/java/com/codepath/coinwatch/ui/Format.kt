package com.codepath.coinwatch.ui

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object Format {

    /** $64,231.18 for big prices, $0.000012 for tiny ones. */
    fun price(value: Double?): String {
        if (value == null) return "—"
        val nf = NumberFormat.getCurrencyInstance(Locale.US)
        when {
            value >= 1.0 -> { nf.minimumFractionDigits = 2; nf.maximumFractionDigits = 2 }
            value >= 0.01 -> { nf.minimumFractionDigits = 4; nf.maximumFractionDigits = 4 }
            else -> { nf.minimumFractionDigits = 2; nf.maximumFractionDigits = 8 }
        }
        return nf.format(value)
    }

    /** +2.35% / -0.80% */
    fun percent(value: Double?): String =
        if (value == null) "—" else String.format(Locale.US, "%+.2f%%", value)

    /** $1.23T / $45.6B / $789.0M */
    fun compact(value: Double?): String {
        if (value == null) return "—"
        val a = abs(value)
        return when {
            a >= 1e12 -> String.format(Locale.US, "$%.2fT", value / 1e12)
            a >= 1e9 -> String.format(Locale.US, "$%.2fB", value / 1e9)
            a >= 1e6 -> String.format(Locale.US, "$%.2fM", value / 1e6)
            else -> price(value)
        }
    }
}
