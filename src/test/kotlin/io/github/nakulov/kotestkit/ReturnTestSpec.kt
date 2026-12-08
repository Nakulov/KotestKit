package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.test.TestType
import io.kotest.core.test.config.TestConfig
import io.kotest.matchers.shouldBe

// Восемь тестов с проверкой 0–8 входов: спека одного файла ReturnTest.kt, делить нельзя.
@Suppress("LargeClass")
class ReturnTestSpec : BehaviorSpec({
    given(name = "корень, 0–8 входов: имя по умолчанию показывает значения, порядок входов сохранён") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0) { 0 }
                shouldReturnTest(expected = 1, input = "a") { 1 }
                shouldReturnTest(expected = 2, input1 = "a", input2 = 1) { _, _ -> 2 }
                shouldReturnTest(expected = 3, input1 = "a", input2 = 1, input3 = null) { _, _, _ -> 3 }
                shouldReturnTest(expected = 4, input1 = 1, input2 = 2, input3 = 3, input4 = 4) { _, _, _, _ -> 4 }
                shouldReturnTest(
                    expected = 5,
                    input1 = 1,
                    input2 = 2,
                    input3 = 3,
                    input4 = 4,
                    input5 = 5,
                ) { _, _, _, _, _ -> 5 }
                shouldReturnTest(
                    expected = 6,
                    input1 = 1,
                    input2 = 2,
                    input3 = 3,
                    input4 = 4,
                    input5 = 5,
                    input6 = 6,
                ) { _, _, _, _, _, _ -> 6 }
                shouldReturnTest(
                    expected = 7,
                    input1 = 1,
                    input2 = 2,
                    input3 = 3,
                    input4 = 4,
                    input5 = 5,
                    input6 = 6,
                    input7 = 7,
                ) { _, _, _, _, _, _, _ -> 7 }
                shouldReturnTest(
                    expected = 8,
                    input1 = 1,
                    input2 = 2,
                    input3 = 3,
                    input4 = 4,
                    input5 = 5,
                    input6 = 6,
                    input7 = 7,
                    input8 = 8,
                ) { _, _, _, _, _, _, _, _ -> 8 }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf(
                    "expected 0",
                    "\"a\" -> 1",
                    "(\"a\", 1) -> 2",
                    "(\"a\", 1, <null>) -> 3",
                    "(1, 2, 3, 4) -> 4",
                    "(1, 2, 3, 4, 5) -> 5",
                    "(1, 2, 3, 4, 5, 6) -> 6",
                    "(1, 2, 3, 4, 5, 6, 7) -> 7",
                    "(1, 2, 3, 4, 5, 6, 7, 8) -> 8",
                )
            }
        }
    }

    given(name = "TestOptions без имени оставляет имя по умолчанию") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(
                    expected = 0,
                    options = TestOptions(config = TestConfig(blockingTest = true)),
                ) { 0 }
            }

            then {
                val test = run.tests.single()
                test.name shouldBe "expected 0"
                test.config?.blockingTest shouldBe true
            }
        }
    }

    given(name = "контейнер: имя по умолчанию показывает значения входов, null как <null>") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldReturnTest(expected = 0, input1 = "a", input2 = 1, input3 = null) { _, _, _ -> 0 }
                }
            }

            then {
                run.childrenOf(path = listOf(element = "g")).single().name shouldBe "(\"a\", 1, <null>) -> 0"
            }
        }
    }

    given(name = "корень и контейнер: разные значения в одном скоупе не дают номеров") {
        `when` {
            val run = runBehaviorSpec {
                shouldReturnTest(expected = 1, input = "a") { text -> text.length }
                shouldReturnTest(expected = 1, input = "b") { text -> text.length }
                Given(name = "g") {
                    shouldReturnTest(expected = 1, input = "a") { text -> text.length }
                    shouldReturnTest(expected = 2, input = "ab") { text -> text.length }
                }
            }

            then {
                run.tests.filter { test -> test.type == TestType.Test }.map { test -> test.name } shouldBe listOf(
                    "\"a\" -> 1",
                    "\"b\" -> 1",
                    "\"a\" -> 1",
                    "\"ab\" -> 2",
                )
            }
        }
    }

    given(name = "полностью одинаковые вызовы сохраняют номер от Kotest") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 1, input = "a") { text -> text.length }
                shouldReturnTest(expected = 1, input = "a") { text -> text.length }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf("\"a\" -> 1", "(1) \"a\" -> 1")
            }
        }
    }

    given(name = "падение в корне, 0–8 входов: первый кадр стека — файл спеки и строка вызова") {
        val lines = mutableListOf<Int>()

        `when` {
            val run = runStringSpec {
                lines += nextLine()
                shouldReturnTest(expected = 999) { 0 }
                lines += nextLine()
                shouldReturnTest(expected = 999, input = 1) { a -> a }
                lines += nextLine()
                shouldReturnTest(expected = 999, input1 = 1, input2 = 1) { a, b -> a + b }
                lines += nextLine()
                shouldReturnTest(expected = 999, input1 = 1, input2 = 1, input3 = 1) { a, b, c -> a + b + c }
                lines += nextLine()
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                ) { a, b, c, d -> a + b + c + d }
                lines += nextLine()
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                ) { a, b, c, d, e -> a + b + c + d + e }
                lines += nextLine()
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                ) { a, b, c, d, e, f -> a + b + c + d + e + f }
                lines += nextLine()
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
                lines += nextLine()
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
                run.tests.map { test -> test.firstFrame() } shouldBe lines.map { line -> "$SPEC_FILE:$line" }
            }
        }
    }

    given(name = "падение в контейнере, 0–8 входов: первый кадр стека — файл спеки и строка вызова") {
        val lines = mutableListOf<Int>()

        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    lines += nextLine()
                    shouldReturnTest(expected = 999) { 0 }
                    lines += nextLine()
                    shouldReturnTest(expected = 999, input = 1) { a -> a }
                    lines += nextLine()
                    shouldReturnTest(expected = 999, input1 = 1, input2 = 1) { a, b -> a + b }
                    lines += nextLine()
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                    ) { a, b, c -> a + b + c }
                    lines += nextLine()
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                        input4 = 1,
                    ) { a, b, c, d -> a + b + c + d }
                    lines += nextLine()
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                        input4 = 1,
                        input5 = 1,
                    ) { a, b, c, d, e -> a + b + c + d + e }
                    lines += nextLine()
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                        input4 = 1,
                        input5 = 1,
                        input6 = 1,
                    ) { a, b, c, d, e, f -> a + b + c + d + e + f }
                    lines += nextLine()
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
                    lines += nextLine()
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
            }

            then {
                run.childrenOf(path = listOf(element = "g")).map { test -> test.firstFrame() } shouldBe
                    lines.map { line -> "$SPEC_FILE:$line" }
            }
        }
    }

    given(name = "своя проверка и другое исключение в блоке: первой идёт настоящая строка в блоке") {
        val lines = mutableListOf<Int>()

        `when` {
            val run = runBehaviorSpec {
                shouldReturnTest(expected = 0, options = TestOptions(name = "проверка в корне")) {
                    lines += nextLine()
                    1 shouldBe 2
                    0
                }
                shouldReturnTest(expected = 0, options = TestOptions(name = "исключение в корне")) {
                    lines += nextLine()
                    error(message = "x")
                }
                Given(name = "g") {
                    shouldReturnTest(expected = 0, options = TestOptions(name = "проверка в контейнере")) {
                        lines += nextLine()
                        1 shouldBe 2
                        0
                    }
                    shouldReturnTest(expected = 0, options = TestOptions(name = "исключение в контейнере")) {
                        lines += nextLine()
                        error(message = "x")
                    }
                }
            }

            then {
                val tests = run.tests.filter { test -> test.type == TestType.Test }
                tests.map { test -> test.result.isErrorOrFailure } shouldBe List(size = 4) { true }
                tests.map { test -> test.firstFrame() } shouldBe lines.map { line -> "$SPEC_FILE:$line" }
            }
        }
    }
})

private const val SPEC_FILE = "ReturnTestSpec.kt"
