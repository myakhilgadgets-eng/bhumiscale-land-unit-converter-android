package com.example.utils

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object FormatUtils {
    private val indianLocale = Locale.forLanguageTag("en-IN")

    fun formatNumber(value: Double, maxDecimals: Int = 4): String {
        if (!value.isFinite() || value == 0.0) return "0"
        val absolute = abs(value)
        if (absolute < 0.00001 || absolute >= 1e11) {
            return String.format(Locale.US, "%.4e", value)
        }
        val decimals = when {
            absolute >= 1000.0 -> minOf(2, maxDecimals)
            absolute >= 1.0 -> maxDecimals
            else -> minOf(6, maxOf(maxDecimals, 4))
        }
        val rounded = try {
            BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).toDouble()
        } catch (_: Exception) {
            value
        }
        val formatter = NumberFormat.getNumberInstance(indianLocale).apply {
            maximumFractionDigits = decimals
            minimumFractionDigits = 0
            isGroupingUsed = true
        }
        return formatter.format(if (rounded == 0.0) 0.0 else rounded)
    }

    fun formatPlainDecimal(value: Double, decimals: Int = 6): String {
        if (!value.isFinite() || value == 0.0) return "0"
        return try {
            BigDecimal.valueOf(value)
                .setScale(decimals, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        } catch (_: Exception) {
            String.format(Locale.US, "%.6f", value)
        }
    }

    fun formatExactFactor(value: Double): String {
        if (!value.isFinite() || value == 0.0) return "0"
        val absolute = abs(value)
        val maxFrac = when {
            absolute >= 100.0 -> 2
            absolute >= 1.0 -> 4
            absolute >= 0.001 -> 6
            else -> return String.format(Locale.US, "%.3e", value)
        }
        val formatter = NumberFormat.getNumberInstance(indianLocale).apply {
            maximumFractionDigits = maxFrac
            minimumFractionDigits = 0
            isGroupingUsed = true
        }
        return formatter.format(value)
    }

    fun formatINR(amount: Double): String {
        if (!amount.isFinite()) return "₹0"
        val formatter = NumberFormat.getCurrencyInstance(indianLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return formatter.format(amount)
    }

    fun formatIndianShort(amount: Double): String {
        if (!amount.isFinite() || amount == 0.0) return "₹0"
        val absolute = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absolute >= 1e7 -> "${sign}₹${String.format(Locale.US, "%.2f", absolute / 1e7)} Cr"
            absolute >= 1e5 -> "${sign}₹${String.format(Locale.US, "%.2f", absolute / 1e5)} L"
            else -> formatINR(amount)
        }
    }

    fun parseNumericInput(raw: String): Double {
        val cleaned = raw.replace(",", "").trim()
        if (cleaned.isEmpty() || cleaned == "-" || cleaned == ".") return 0.0
        val parsed = cleaned.toDoubleOrNull() ?: return 0.0
        return if (parsed.isFinite()) parsed else 0.0
    }
}
