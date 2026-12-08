package io.github.nakulov.kotestkit.readme

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.shouldThrowTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.test.config.TestConfig
import io.kotest.datatest.withContexts
import io.kotest.matchers.doubles.plusOrMinus
import io.mockk.every
import io.mockk.mockk
import kotlin.time.Duration.Companion.seconds

private const val RU_TAX_RATE = 20
private const val PRICE_TOLERANCE = 1e-12
private const val PRICE_PER_KILO = 0.333
private const val ROUNDED_PRICE_TOLERANCE = 1e-3

class FragmentsExample : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val rates = mockk<TaxRates>()
    val calculator = TaxCalculator(rates)
    val queue = TaskQueue()
    val task = "отправить письмо"
    val discount = Discount(percent = 10)

    // значение, с заглушкой мока
    shouldReturnTest(expected = 20, options = TestOptions(name = "налог по ставке страны")) {
        every { rates.rateFor(country = "RU") } returns RU_TAX_RATE
        calculator.tax(price = 100, country = "RU")
    }

    // состояние, которое можно вернуть из блока
    shouldReturnTest(expected = 1, options = TestOptions(name = "размер после добавления")) {
        queue.add(task)
        queue.size
    }

    // значение, вход показан в имени теста
    shouldReturnTest(expected = 90, input = 100) { price -> discount.apply(price) }

    // настройки теста
    shouldReturnTest(
        expected = 180,
        options = TestOptions(name = "цена со скидкой", config = TestConfig(timeout = 1.seconds)),
    ) {
        discount.apply(price = 200)
    }

    // исключение
    shouldThrowTest<RuntimeException> { Discount(percent = 150) }

    shouldThrowExactlyTest<IllegalArgumentException> { Discount(percent = 150) }

    shouldThrowWithMessageTest<IllegalArgumentException>(message = "Скидка должна быть от 0 до 100: 150") {
        Discount(percent = 150)
    }

    // набор случаев
    withGivens(
        nameFn = { case -> "цена: ${case.arg2}" },
        case(arg1 = 270, arg2 = 300),
        case(arg1 = 360, arg2 = 400),
    ) { expected, price ->
        shouldReturnTest(expected) { discount.apply(price) }
    }

    // общая подготовка
    given(name = "скидка 50%") {
        val half = Discount(percent = 50)
        shouldReturnTest(expected = 50) { half.apply(price = 100) }
        shouldReturnTest(expected = 0) { half.apply(price = 0) }
    }

    // матчер: в наборе случаев имя даёт nameFn
    withGivens(
        nameFn = { case -> "цена: ${case.arg2}, вес: ${case.arg3}" },
        case(arg1 = 2.5, arg2 = 5.0, arg3 = 2.0),
    ) { expected, price, kilos ->
        shouldReturnTest(expected plusOrMinus PRICE_TOLERANCE) { getPricePerKilo(price, kilos) }
    }

    // матчер в корне спеки: имя задаём сами
    shouldReturnTest(
        expected = PRICE_PER_KILO plusOrMinus ROUNDED_PRICE_TOLERANCE,
        options = TestOptions(name = "цена за килограмм"),
    ) {
        getPricePerKilo(price = 1.0, kilos = 3.0)
    }

    // случай вне стандарта
    // Вне стандарта: один набор данных на разные given, см. #NN
    withContexts(first = 1, second = 2) { n ->
        given(name = "пустой кэш") {
            shouldReturnTest(n) { n }
        }
        given(name = "заполненный кэш") {
            shouldReturnTest(n) { n }
        }
    }
})
