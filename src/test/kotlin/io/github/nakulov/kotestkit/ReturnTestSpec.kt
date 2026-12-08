package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.test.config.TestConfig
import io.kotest.matchers.shouldBe

private const val SPEC_FILE = "ReturnTestSpec.kt"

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
                run.getTestNames() shouldBe listOf(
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
                run.getChildNames(path = emptyList()) shouldBe listOf(element = "expected 0")
                run.getChildBlockingFlags(path = emptyList()) shouldBe listOf(element = true)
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
                run.getChildNames(path = listOf(element = "g")) shouldBe listOf(element = "(\"a\", 1, <null>) -> 0")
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
                run.getLeafNames() shouldBe listOf(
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
                run.getTestNames() shouldBe listOf("\"a\" -> 1", "(1) \"a\" -> 1")
            }
        }
    }

    given(name = "падение в корне, 0–8 входов: первый кадр стека — файл спеки и строка вызова") {
        val frames = mutableListOf<String>()

        `when` {
            val run = runStringSpec {
                frames += nextFrame(fileName = SPEC_FILE)
                shouldReturnTest(expected = 999) { 0 }
                frames += nextFrame(fileName = SPEC_FILE)
                shouldReturnTest(expected = 999, input = 1) { a -> a }
                frames += nextFrame(fileName = SPEC_FILE)
                shouldReturnTest(expected = 999, input1 = 1, input2 = 1) { a, b -> a + b }
                frames += nextFrame(fileName = SPEC_FILE)
                shouldReturnTest(expected = 999, input1 = 1, input2 = 1, input3 = 1) { a, b, c -> a + b + c }
                frames += nextFrame(fileName = SPEC_FILE)
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                ) { a, b, c, d -> a + b + c + d }
                frames += nextFrame(fileName = SPEC_FILE)
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                ) { a, b, c, d, e -> a + b + c + d + e }
                frames += nextFrame(fileName = SPEC_FILE)
                shouldReturnTest(
                    expected = 999,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                ) { a, b, c, d, e, f -> a + b + c + d + e + f }
                frames += nextFrame(fileName = SPEC_FILE)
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
                frames += nextFrame(fileName = SPEC_FILE)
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
                run.getChildFirstFrames(path = emptyList()) shouldBe frames
            }
        }
    }

    given(name = "падение в контейнере, 0–8 входов: первый кадр стека — файл спеки и строка вызова") {
        val frames = mutableListOf<String>()

        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    frames += nextFrame(fileName = SPEC_FILE)
                    shouldReturnTest(expected = 999) { 0 }
                    frames += nextFrame(fileName = SPEC_FILE)
                    shouldReturnTest(expected = 999, input = 1) { a -> a }
                    frames += nextFrame(fileName = SPEC_FILE)
                    shouldReturnTest(expected = 999, input1 = 1, input2 = 1) { a, b -> a + b }
                    frames += nextFrame(fileName = SPEC_FILE)
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                    ) { a, b, c -> a + b + c }
                    frames += nextFrame(fileName = SPEC_FILE)
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                        input4 = 1,
                    ) { a, b, c, d -> a + b + c + d }
                    frames += nextFrame(fileName = SPEC_FILE)
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                        input4 = 1,
                        input5 = 1,
                    ) { a, b, c, d, e -> a + b + c + d + e }
                    frames += nextFrame(fileName = SPEC_FILE)
                    shouldReturnTest(
                        expected = 999,
                        input1 = 1,
                        input2 = 1,
                        input3 = 1,
                        input4 = 1,
                        input5 = 1,
                        input6 = 1,
                    ) { a, b, c, d, e, f -> a + b + c + d + e + f }
                    frames += nextFrame(fileName = SPEC_FILE)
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
                    frames += nextFrame(fileName = SPEC_FILE)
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
                run.getChildFirstFrames(path = listOf(element = "g")) shouldBe frames
            }
        }
    }

    given(name = "своя проверка и другое исключение в блоке: первой идёт настоящая строка в блоке") {
        val frames = mutableListOf<String>()

        `when` {
            val run = runBehaviorSpec {
                shouldReturnTest(expected = 0, options = TestOptions(name = "проверка в корне")) {
                    frames += nextFrame(fileName = SPEC_FILE)
                    1 shouldBe 2
                    0
                }
                shouldReturnTest(expected = 0, options = TestOptions(name = "исключение в корне")) {
                    frames += nextFrame(fileName = SPEC_FILE)
                    error(message = "x")
                }
                Given(name = "g") {
                    shouldReturnTest(expected = 0, options = TestOptions(name = "проверка в контейнере")) {
                        frames += nextFrame(fileName = SPEC_FILE)
                        1 shouldBe 2
                        0
                    }
                    shouldReturnTest(expected = 0, options = TestOptions(name = "исключение в контейнере")) {
                        frames += nextFrame(fileName = SPEC_FILE)
                        error(message = "x")
                    }
                }
            }

            then {
                run.getLeafFailures() shouldBe listOf(true, true, true, true)
                run.getLeafFirstFrames() shouldBe frames
            }
        }
    }
})
