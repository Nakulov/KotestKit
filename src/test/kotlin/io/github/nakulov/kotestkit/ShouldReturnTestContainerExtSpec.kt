package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.BEHAVIOR_CONTAINERS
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
import io.kotest.core.test.TestType
import io.kotest.core.test.config.TestConfig
import io.kotest.matchers.shouldBe

class ShouldReturnTestContainerExtSpec : BehaviorSpec({
    given(name = "контейнеры BehaviorSpec, 0–8 входов: каждый вызов создаёт один успешный конечный тест") {
        `when` {
            val run = runBehaviorSpec {
                inEachContainer { allForms() }
            }

            then {
                BEHAVIOR_CONTAINERS.forEach { path ->
                    val tests = run.childrenOf(path)
                    tests.map { test -> test.name } shouldBe makeDefaultNames()
                    tests.map { test -> test.result.isSuccess } shouldBe List(size = 9) { true }
                    tests.map { test -> test.type } shouldBe List(size = 9) { TestType.Test }
                    tests.map { test -> test.prefix } shouldBe List(size = 9) { null }
                }
            }
        }
    }

    given(name = "контейнер, 0–8 входов: options.name заменяет имя") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    allForms { index -> TestOptions(name = "$index") }
                }
            }

            then {
                run.childrenOf(path = listOf(element = "g")).map { test -> test.name } shouldBe
                    List(size = 9) { index -> "$index" }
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
                run.childrenOf(path = listOf(element = "g")).map { test -> test.result.isFailure } shouldBe
                    List(size = 9) { true }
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
                run.childrenOf(path = listOf(element = "c")).map { test -> test.result.isSuccess } shouldBe
                    listOf(true, true)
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
                val tests = run.childrenOf(path = listOf(element = "g"))
                tests.map { test -> test.name } shouldBe listOf("упавшая", "следующая")
                tests.map { test -> test.result.isFailure } shouldBe listOf(true, false)
                tests.map { test -> test.result.isSuccess } shouldBe listOf(false, true)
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
                val test = run.childrenOf(path = listOf(element = "g")).single()
                test.config?.enabled shouldBe false
                test.result.isIgnored shouldBe true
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
                run.childrenOf(path = listOf(element = "g")).single().config?.blockingTest shouldBe true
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
                runs.forEach { run ->
                    val test = run.childrenOf(path = listOf(element = "c")).single()
                    test.name shouldBe "expected 0"
                    test.result.isSuccess shouldBe true
                    test.type shouldBe TestType.Test
                    test.prefix shouldBe null
                }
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
                run.childrenOf(path = listOf(element = "g")).map { test -> test.result.isSuccess } shouldBe
                    listOf(true, true)
            }
        }
    }
})

/** Все формы с 0–8 входами: конкатенация в ожидании заодно проверяет порядок входов. */
private suspend fun ContainerScope.allForms(optionsFunction: (index: Int) -> TestOptions = { TestOptions() }) {
    formsWithUpTo2Inputs(optionsFunction = optionsFunction)
    formsWith3To4Inputs(optionsFunction = optionsFunction)
    formsWith5To6Inputs(optionsFunction = optionsFunction)
    formsWith7To8Inputs(optionsFunction = optionsFunction)
}

private fun ((Int) -> TestOptions).optionsAt(index: Int): TestOptions = this(index)

private suspend fun ContainerScope.formsWithUpTo2Inputs(optionsFunction: (index: Int) -> TestOptions) {
    shouldReturnTest(expected = "", options = optionsFunction.optionsAt(index = 0)) { "" }
    shouldReturnTest(expected = "1", input = "1", options = optionsFunction.optionsAt(index = 1)) { a -> a }
    shouldReturnTest(
        expected = "12",
        input1 = "1",
        input2 = "2",
        options = optionsFunction.optionsAt(index = 2),
    ) { a, b -> a + b }
}

private suspend fun ContainerScope.formsWith3To4Inputs(optionsFunction: (index: Int) -> TestOptions) {
    shouldReturnTest(
        expected = "123",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        options = optionsFunction.optionsAt(index = 3),
    ) { a, b, c -> a + b + c }
    shouldReturnTest(
        expected = "1234",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        options = optionsFunction.optionsAt(index = 4),
    ) { a, b, c, d -> a + b + c + d }
}

private suspend fun ContainerScope.formsWith5To6Inputs(optionsFunction: (index: Int) -> TestOptions) {
    shouldReturnTest(
        expected = "12345",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        input5 = "5",
        options = optionsFunction.optionsAt(index = 5),
    ) { a, b, c, d, e -> a + b + c + d + e }
    shouldReturnTest(
        expected = "123456",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        input5 = "5",
        input6 = "6",
        options = optionsFunction.optionsAt(index = 6),
    ) { a, b, c, d, e, f -> a + b + c + d + e + f }
}

private suspend fun ContainerScope.formsWith7To8Inputs(optionsFunction: (index: Int) -> TestOptions) {
    shouldReturnTest(
        expected = "1234567",
        input1 = "1",
        input2 = "2",
        input3 = "3",
        input4 = "4",
        input5 = "5",
        input6 = "6",
        input7 = "7",
        options = optionsFunction.optionsAt(index = 7),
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
        options = optionsFunction.optionsAt(index = 8),
    ) { a, b, c, d, e, f, g, h -> a + b + c + d + e + f + g + h }
}
