package io.github.nakulov.kotestkit.readme

private const val PERCENT = 100

class TaxCalculator(
    private val rates: TaxRates,
) {

    fun tax(price: Int, country: String): Int = price * rates.rateFor(country) / PERCENT
}
