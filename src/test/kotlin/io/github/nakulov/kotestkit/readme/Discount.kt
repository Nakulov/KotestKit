package io.github.nakulov.kotestkit.readme

private const val MAX_PERCENT = 100

class Discount(
    val percent: Int,
) {

    init {
        require(percent in 0..MAX_PERCENT) { "Скидка должна быть от 0 до 100: $percent" }
    }

    fun apply(price: Int): Int = price - price * percent / MAX_PERCENT
}
