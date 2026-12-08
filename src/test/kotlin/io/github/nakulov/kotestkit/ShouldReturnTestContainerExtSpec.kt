package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.inEachContainer
import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.testing.runDescribeSpec
import io.github.nakulov.kotestkit.testing.runExpectSpec
import io.github.nakulov.kotestkit.testing.runFeatureSpec
import io.github.nakulov.kotestkit.testing.runFreeSpec
import io.github.nakulov.kotestkit.testing.runFunSpec
import io.github.nakulov.kotestkit.testing.runShouldSpec
import io.github.nakulov.kotestkit.testing.runWordSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.spec.style.scopes.ContainerScope
import io.kotest.core.test.config.TestConfig
import io.kotest.matchers.shouldBe

class ShouldReturnTestContainerExtSpec : BehaviorSpec({
    given(name = "контейнеры BehaviorSpec, 0–8 входов: каждый вызов создаёт один успешный конечный тест") {
        `when` {
            val run = runBehaviorSpec {
                inEachContainer { allForms() }
            }

            then {
                run.getChildSnapshots(path = listOf(element = "withGivens")) shouldBe makeDefaultSnapshots()
                run.getChildSnapshots(path = listOf(element = "Context")) shouldBe makeDefaultSnapshots()
                run.getChildSnapshots(path = listOf(element = "Given")) shouldBe makeDefaultSnapshots()
                run.getChildSnapshots(path = listOf("g", "When")) shouldBe makeDefaultSnapshots()
            }
        }
    }

    given(name = "контейнер, 0–8 входов: options.name заменяет имя") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    allForms(options = TestOptions(name = "named"))
                }
            }

            then {
                run.getChildNames(path = listOf(element = "g")) shouldBe makeNamedOptionNames()
            }
        }
    }

    given(name = "контейнер, 0–8 входов: тест падает при неверном ожидании") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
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
            }

            then {
                run.getChildFailures(path = listOf(element = "g")) shouldBe makeNineFailures()
            }
        }
    }

    given(name = "контейнер, 0 и 1 вход: testCase в блоке — сам тест, а не контейнер") {
        val names = mutableListOf<String>()

        `when` {
            val run = runFunSpec {
                context(name = "c") {
                    shouldReturnTest(expected = 0) {
                        names += testCase.name.name
                        0
                    }
                    shouldReturnTest(expected = 1, input = 1) { a ->
                        names += testCase.name.name
                        a
                    }
                }
            }

            then {
                run.getChildSuccesses(path = listOf(element = "c")) shouldBe listOf(true, true)
                names shouldBe listOf("expected 0", "1 -> 1")
            }
        }
    }

    given(name = "контейнер: падение проверки не отменяет следующую") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldReturnTest(expected = 999, options = TestOptions(name = "упавшая")) { 0 }
                    shouldReturnTest(expected = 0, options = TestOptions(name = "следующая")) { 0 }
                }
            }

            then {
                run.getChildNames(path = listOf(element = "g")) shouldBe listOf("упавшая", "следующая")
                run.getChildFailures(path = listOf(element = "g")) shouldBe listOf(true, false)
                run.getChildSuccesses(path = listOf(element = "g")) shouldBe listOf(false, true)
            }
        }
    }

    given(name = "контейнер: enabled = false отключает тест") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldReturnTest(
                        expected = 999,
                        options = TestOptions(config = TestConfig(enabled = false)),
                    ) { 0 }
                }
            }

            then {
                run.getChildEnabledFlags(path = listOf(element = "g")) shouldBe listOf(element = false)
                run.getChildIgnoredFlags(path = listOf(element = "g")) shouldBe listOf(element = true)
            }
        }
    }

    given(name = "контейнер: blockingTest доходит до Kotest") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldReturnTest(
                        expected = 0,
                        options = TestOptions(config = TestConfig(blockingTest = true)),
                    ) { 0 }
                }
            }

            then {
                run.getChildBlockingFlags(path = listOf(element = "g")) shouldBe listOf(element = true)
            }
        }
    }

    given(name = "контейнер любого стиля: вызов создаёт один успешный конечный тест") {
        `when` {
            val runs = listOf(
                runFunSpec { context(name = "c") { shouldReturnTest(expected = 0) { 0 } } },
                runDescribeSpec { describe(name = "c") { shouldReturnTest(expected = 0) { 0 } } },
                runFreeSpec { "c" - { shouldReturnTest(expected = 0) { 0 } } },
                runWordSpec { "c" should { shouldReturnTest(expected = 0) { 0 } } },
                runShouldSpec { context(name = "c") { shouldReturnTest(expected = 0) { 0 } } },
                runExpectSpec { context(name = "c") { shouldReturnTest(expected = 0) { 0 } } },
                runFeatureSpec { feature(name = "c") { shouldReturnTest(expected = 0) { 0 } } },
            )

            then {
                runs.getChildSnapshots(path = listOf(element = "c")) shouldBe makeSevenSingleSnapshots()
            }
        }
    }

    given(name = "контейнер: явные типы и null в ожидании компилируются и работают") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldReturnTest<Int, String>(expected = 1, input = "a") { text -> text.length }
                    shouldReturnTest(expected = null, input = "b") { _ -> null }
                }
            }

            then {
                run.getChildSuccesses(path = listOf(element = "g")) shouldBe listOf(true, true)
            }
        }
    }
})

// Все формы с 0–8 входами: конкатенация в ожидании заодно проверяет порядок входов.
private suspend fun ContainerScope.allForms(options: TestOptions = TestOptions()) {
    formsWithUpTo2Inputs(options)
    formsWith3To4Inputs(options)
    formsWith5To6Inputs(options)
    formsWith7To8Inputs(options)
}

private suspend fun ContainerScope.formsWithUpTo2Inputs(options: TestOptions) {
    shouldReturnTest(expected = "", options = options) { "" }
    shouldReturnTest(expected = "1", input = "1", options = options) { a -> a }
    shouldReturnTest(
        expected = "12",
        input1 = "1",
        input2 = "2",
        options = options,
    ) { a, b -> a + b }
}

private suspend fun ContainerScope.formsWith3To4Inputs(options: TestOptions) {
    shouldReturnTest(
        expected = "123",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        options = options,
    ) { a, b, c -> a + b + c }
    shouldReturnTest(
        expected = "1234",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        options = options,
    ) { a, b, c, d -> a + b + c + d }
}

private suspend fun ContainerScope.formsWith5To6Inputs(options: TestOptions) {
    shouldReturnTest(
        expected = "12345",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        input5 = "5",
        options = options,
    ) { a, b, c, d, e -> a + b + c + d + e }
    shouldReturnTest(
        expected = "123456",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        input5 = "5",
        input6 = "6",
        options = options,
    ) { a, b, c, d, e, f -> a + b + c + d + e + f }
}

private suspend fun ContainerScope.formsWith7To8Inputs(options: TestOptions) {
    shouldReturnTest(
        expected = "1234567",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        input5 = "5",
        input6 = "6",
        input7 = "7",
        options = options,
    ) { a, b, c, d, e, f, g -> a + b + c + d + e + f + g }
    shouldReturnTest(
        expected = "12345678",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        input5 = "5",
        input6 = "6",
        input7 = "7",
        input8 = "8",
        options = options,
    ) { a, b, c, d, e, f, g, h -> a + b + c + d + e + f + g + h }
}
