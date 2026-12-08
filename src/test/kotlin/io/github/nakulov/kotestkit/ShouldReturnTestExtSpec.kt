package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe

class ShouldReturnTestExtSpec : StringSpec({
    "StringSpec, 0–8 входов без options: каждый вызов регистрирует один успешный тест" {
        val run = runStringSpec {
            shouldReturnTest(0) { 0 }
            shouldReturnTest(1, 1) { a -> a }
            shouldReturnTest(2, 1, 1) { a, b -> a + b }
            shouldReturnTest(3, 1, 1, 1) { a, b, c -> a + b + c }
            shouldReturnTest(4, 1, 1, 1, 1) { a, b, c, d -> a + b + c + d }
            shouldReturnTest(5, 1, 1, 1, 1, 1) { a, b, c, d, e -> a + b + c + d + e }
            shouldReturnTest(6, 1, 1, 1, 1, 1, 1) { a, b, c, d, e, f -> a + b + c + d + e + f }
            shouldReturnTest(7, 1, 1, 1, 1, 1, 1, 1) { a, b, c, d, e, f, g -> a + b + c + d + e + f + g }
            shouldReturnTest(8, 1, 1, 1, 1, 1, 1, 1, 1) { a, b, c, d, e, f, g, h -> a + b + c + d + e + f + g + h }
        }

        run.tests.map { it.result.isSuccess } shouldBe List(9) { true }
    }

    "BehaviorSpec, 0 и 1 вход: каждый вызов регистрирует один успешный тест" {
        val run = runBehaviorSpec {
            shouldReturnTest(3) { 3 }
            shouldReturnTest(3, 1) { input -> input + 2 }
            shouldReturnTest(3, options = TestOptions("0 входов")) { 3 }
            shouldReturnTest(3, 1, options = TestOptions("1 вход")) { input -> input + 2 }
        }

        run.tests.map { it.name } shouldBe listOf(
            "expected 3",
            "1 -> 3",
            "0 входов",
            "1 вход",
        )
        run.tests.map { it.result.isSuccess } shouldBe List(4) { true }
    }

    "0–8 входов: тест падает при неверном ожидании" {
        val run = runStringSpec {
            shouldReturnTest(999) { 0 }
            shouldReturnTest(999, 1) { a -> a }
            shouldReturnTest(999, 1, 1) { a, b -> a + b }
            shouldReturnTest(999, 1, 1, 1) { a, b, c -> a + b + c }
            shouldReturnTest(999, 1, 1, 1, 1) { a, b, c, d -> a + b + c + d }
            shouldReturnTest(999, 1, 1, 1, 1, 1) { a, b, c, d, e -> a + b + c + d + e }
            shouldReturnTest(999, 1, 1, 1, 1, 1, 1) { a, b, c, d, e, f -> a + b + c + d + e + f }
            shouldReturnTest(999, 1, 1, 1, 1, 1, 1, 1) { a, b, c, d, e, f, g -> a + b + c + d + e + f + g }
            shouldReturnTest(999, 1, 1, 1, 1, 1, 1, 1, 1) { a, b, c, d, e, f, g, h -> a + b + c + d + e + f + g + h }
        }

        run.tests.map { it.result.isFailure } shouldBe List(9) { true }
    }

    "один вход и лямбда без объявленных параметров: один тест, и он падает" {
        val run = runStringSpec {
            shouldReturnTest(999, 1) { 0 }
        }

        run.tests.single().result.isFailure shouldBe true
    }

    "BehaviorSpec: тест падает при неверном ожидании" {
        val run = runBehaviorSpec {
            shouldReturnTest(999) { 3 }
        }

        run.tests.single().result.isFailure shouldBe true
    }

    "withGivens: неверное ожидание роняет конечный тест, а не контейнер" {
        val run = runBehaviorSpec {
            withGivens(nameFn = { "c" }, case(1)) { _ ->
                shouldReturnTest(999) { 3 }
            }
        }

        run.childrenOf(listOf("c")).single().result.isFailure shouldBe true
        run.tests.single { it.path == listOf("c") }.result.isSuccess shouldBe true
    }

    "матчер plusOrMinus как ожидание: верное значение проходит, неверное падает" {
        val run = runStringSpec {
            shouldReturnTest(0.3 plusOrMinus 1e-9, options = TestOptions(name = "верное")) { 0.1 + 0.2 }
            shouldReturnTest(0.3 plusOrMinus 1e-9, options = TestOptions(name = "неверное")) { 0.4 }
        }

        run.tests.map { it.name } shouldBe listOf("верное", "неверное")
        run.tests.first().result.isSuccess shouldBe true
        run.tests.last().result.isFailure shouldBe true
    }

    "явные типы и null в ожидании компилируются и работают" {
        val run = runStringSpec {
            shouldReturnTest<Int, String>(1, "a") { it.length }
            shouldReturnTest(null, "b") { _ -> null }
            shouldReturnTest<Int?, String>(null, "c") { null }
        }

        run.tests.map { it.name } shouldBe listOf("\"a\" -> 1", "\"b\" -> <null>", "\"c\" -> <null>")
        run.tests.map { it.result.isSuccess } shouldBe List(3) { true }
    }
})
