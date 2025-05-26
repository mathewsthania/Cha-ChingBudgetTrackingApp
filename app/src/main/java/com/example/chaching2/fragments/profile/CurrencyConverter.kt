package com.example.chaching2.fragments.profile

object CurrencyConverter {
    private val exchangeRates = mapOf(
        "ZAR" to 1.0,
        "USD" to 1 / 17.85,
        "EUR" to 1 / 20.26,
        "GBP" to 1 / 24.16,
        "JPY" to 1 / 0.13,
        "INR" to 1 / 0.21
    )

    private val symbols = mapOf(
        "ZAR" to "R",
        "USD" to "$",
        "EUR" to "€",
        "GBP" to "£",
        "JPY" to "¥",
        "INR" to "₹"
    )

    fun convert(amountZar: Double, currency: String): Double {
        return exchangeRates[currency] ?: 1.0 * amountZar
    }

    fun format(amountZar: Double, currency: String): String {
        val rate = exchangeRates[currency] ?: 1.0
        val symbol = symbols[currency] ?: ""
        val converted = amountZar * rate
        return "$symbol${"%.2f".format(converted)}"
    }
}