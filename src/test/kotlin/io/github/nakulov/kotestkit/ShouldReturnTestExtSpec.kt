package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe

class ShouldReturnTestExtSpec : BehaviorSpec({
    given(name = "StringSpec, 0–8 входов без options: каждый вызов регистрирует один успешный тест") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0) { 0 }
                shouldReturnTest(expected = 1, input = 1) { a -> a }
                shouldReturnTest(expected = 2, input1 = 1, input2 = 1) { a, b -> a + b }
                shouldReturnTest(expected = 3, input1 = 1, input2 = 1, input3 = 1) { a, b, c -> a + b + c }
                shouldReturnTest(
                    expected = 4,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                ) { a, b, c, d -> a + b + c + d }
                shouldReturnTest(
                    expected = 5,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                ) { a, b, c, d, e -> a + b + c + d + e }
                shouldReturnTest(
                    expected = 6,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                ) { a, b, c, d, e, f -> a + b + c + d + e + f }
                shouldReturnTest(
                    expected = 7,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                    input7 = 1,
                ) { a, b, c, d, e, f, g -> a + b + c + d + e + f + g }
                shouldReturnTest(
                    expected = 8,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                    input7 = 1,
                    input8 = 1,
                ) { a, b, c, d, e, f, g, h -> a + b + c + d + e + f + g + h }
            }

            then {
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 9) { true }
            }
        }
    }

    given(name = "BehaviorSpec, 0 и 1 вход: каждый вызов регистрирует один успешный тест") {
        `when` {
            val run = runBehaviorSpec {
                shouldReturnTest(expected = 3) { 3 }
                shouldReturnTest(expected = 3, input = 1) { input -> input + 2 }
                shouldReturnTest(expected = 3, options = TestOptions(name = "0 входов")) { 3 }
                shouldReturnTest(expected = 3, input = 1, options = TestOptions(name = "1 вход")) { input -> input + 2 }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf(
                    "expected 3",
                    "1 -> 3",
                    "0 входов",
                    "1 вход",
                )
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 4) { true }
            }
        }
    }

    given(name = "0–8 входов: тест падает при неверном ожидании") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 999) { 0 }
                shouldReturnTest(expected = 999, input = 1) { a -> a }
                shouldReturnTest(expected = 999, input1 = 1, input2 = 1) { a, b -> a + b }
                shouldReturnTest(expected = 999, input1 = 1, input2 = 1, input3 = 1) { a, b, c -> a + b + c }
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                ) { a, b, c, d -> a + b + c + d }
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                ) { a, b, c, d, e -> a + b + c + d + e }
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                ) { a, b, c, d, e, f -> a + b + c + d + e + f }
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                    input7 = 1,
                ) { a, b, c, d, e, f, g -> a + b + c + d + e + f + g }
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                    input7 = 1,
                    input8 = 1,
                ) { a, b, c, d, e, f, g, h -> a + b + c + d + e + f + g + h }
            }

            then {
                run.tests.map { test -> test.result.isFailure } shouldBe List(size = 9) { true }
            }
        }
    }

    given(name = "один вход и лямбда без объявленных параметров: один тест, и он падает") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 999, input = 1) { 0 }
            }

            then {
                run.tests.single().result.isFailure shouldBe true
            }
        }
    }

    given(name = "BehaviorSpec: тест падает при неверном ожидании") {
        `when` {
            val run = runBehaviorSpec {
                shouldReturnTest(expected = 999) { 3 }
            }

            then {
                run.tests.single().result.isFailure shouldBe true
            }
        }
    }

    given(name = "withGivens: неверное ожидание роняет конечный тест, а не контейнер") {
        `when` {
            val run = runBehaviorSpec {
                withGivens(nameFn = { "c" }, case(arg1 = 1)) { _ ->
                    shouldReturnTest(expected = 999) { 3 }
                }
            }

            then {
                run.childrenOf(listOf(element = "c")).single().result.isFailure shouldBe true
                run.tests.single { test -> test.path == listOf(element = "c") }.result.isSuccess shouldBe true
            }
        }
    }

    given(name = "матчер plusOrMinus как ожидание: верное значение проходит, неверное падает") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0.3 plusOrMinus 1e-9, options = TestOptions(name = "верное")) { 0.1 + 0.2 }
                shouldReturnTest(expected = 0.3 plusOrMinus 1e-9, options = TestOptions(name = "неверное")) { 0.4 }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf("верное", "неверное")
                run.tests.first().result.isSuccess shouldBe true
                run.tests.last().result.isFailure shouldBe true
            }
        }
    }

    given(name = "явные типы и null в ожидании компилируются и работают") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest<Int, String>(expected = 1, input = "a") { input -> input.length }
                shouldReturnTest(expected = null, input = "b") { _ -> null }
                shouldReturnTest<Int?, String>(expected = null, input = "c") { null }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf("\"a\" -> 1", "\"b\" -> <null>", "\"c\" -> <null>")
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 3) { true }
            }
        }
    }
})
