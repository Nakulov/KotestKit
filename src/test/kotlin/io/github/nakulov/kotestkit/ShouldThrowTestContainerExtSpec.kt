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
import io.kotest.core.test.config.TestConfig
import io.kotest.matchers.shouldBe

class ShouldThrowTestContainerExtSpec : BehaviorSpec({
    given(name = "контейнеры BehaviorSpec: каждый вызов создаёт один успешный конечный тест") {
        val expected = listOf(
            "throws IllegalStateException true Test null",
            "throws IllegalStateException: \"x\" true Test null",
            "throws exactly IllegalStateException true Test null",
        )

        `when` {
            val run = runBehaviorSpec {
                inEachContainer {
                    shouldThrowTest<IllegalStateException> { error(message = "x") }
                    shouldThrowWithMessageTest<IllegalStateException>(message = "x") { error(message = "x") }
                    shouldThrowExactlyTest<IllegalStateException> { error(message = "x") }
                }
            }

            then {
                run.getChildSnapshots(path = listOf(element = "withGivens")) shouldBe expected
                run.getChildSnapshots(path = listOf(element = "Context")) shouldBe expected
                run.getChildSnapshots(path = listOf(element = "Given")) shouldBe expected
                run.getChildSnapshots(path = listOf("g", "When")) shouldBe expected
            }
        }
    }

    given(name = "контейнер: options.name заменяет имя") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldThrowTest<IllegalStateException>(options = TestOptions(name = "0")) {
                        error(message = "x")
                    }
                    shouldThrowWithMessageTest<IllegalStateException>(
                        message = "x",
                        options = TestOptions(name = "1"),
                    ) { error(message = "x") }
                    shouldThrowExactlyTest<IllegalStateException>(options = TestOptions(name = "2")) {
                        error(message = "x")
                    }
                }
            }

            then {
                run.getChildNames(path = listOf(element = "g")) shouldBe listOf("0", "1", "2")
            }
        }
    }

    given(name = "контейнер: у каждого вызова своя проверка") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldThrowTest<RuntimeException>(options = TestOptions(name = "наследник подходит")) {
                        error(message = "x")
                    }
                    shouldThrowExactlyTest<RuntimeException>(options = TestOptions(name = "наследник не подходит")) {
                        error(message = "x")
                    }
                    shouldThrowWithMessageTest<IllegalStateException>(
                        message = "y",
                        options = TestOptions(name = "другое сообщение"),
                    ) { error(message = "x") }
                }
            }

            then {
                run.getChildSuccesses(path = listOf(element = "g")) shouldBe listOf(true, false, false)
            }
        }
    }

    given(name = "контейнер: тест падает, если исключения нет") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldThrowTest<IllegalStateException> { }
                    shouldThrowWithMessageTest<IllegalStateException>(message = "x") { }
                    shouldThrowExactlyTest<IllegalStateException> { }
                }
            }

            then {
                run.getChildFailures(path = listOf(element = "g")) shouldBe List(size = 3) { true }
            }
        }
    }

    given(name = "контейнер: падение проверки не отменяет следующую") {
        `when` {
            val run = runBehaviorSpec {
                Given(name = "g") {
                    shouldThrowTest<IllegalStateException>(options = TestOptions(name = "упавшая")) { }
                    shouldThrowTest<IllegalStateException>(options = TestOptions(name = "следующая")) {
                        error(message = "x")
                    }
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
                    shouldThrowTest<IllegalStateException>(
                        options = TestOptions(config = TestConfig(enabled = false)),
                    ) { }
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
                    shouldThrowTest<IllegalStateException>(
                        options = TestOptions(config = TestConfig(blockingTest = true)),
                    ) { error(message = "x") }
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
                runFunSpec {
                    context(name = "c") { shouldThrowTest<IllegalStateException> { error(message = "x") } }
                },
                runDescribeSpec {
                    describe(name = "c") { shouldThrowTest<IllegalStateException> { error(message = "x") } }
                },
                runFreeSpec { "c" - { shouldThrowTest<IllegalStateException> { error(message = "x") } } },
                runWordSpec { "c" should { shouldThrowTest<IllegalStateException> { error(message = "x") } } },
                runShouldSpec {
                    context(name = "c") { shouldThrowTest<IllegalStateException> { error(message = "x") } }
                },
                runExpectSpec {
                    context(name = "c") { shouldThrowTest<IllegalStateException> { error(message = "x") } }
                },
                runFeatureSpec {
                    feature(name = "c") { shouldThrowTest<IllegalStateException> { error(message = "x") } }
                },
            )

            then {
                runs.getChildSnapshots(path = listOf(element = "c")) shouldBe
                    List(size = 7) { "throws IllegalStateException true Test null" }
            }
        }
    }

    given(name = "контейнер: testCase в блоке — сам тест, а не контейнер") {
        val names = mutableListOf<String>()

        `when` {
            val run = runFunSpec {
                context(name = "c") {
                    shouldThrowTest<IllegalStateException> {
                        names += testCase.name.name
                        error(message = "x")
                    }
                    shouldThrowWithMessageTest<IllegalStateException>(message = "x") {
                        names += testCase.name.name
                        error(message = "x")
                    }
                    shouldThrowExactlyTest<IllegalStateException> {
                        names += testCase.name.name
                        error(message = "x")
                    }
                }
            }

            then {
                run.getChildSuccesses(path = listOf(element = "c")) shouldBe List(size = 3) { true }
                names shouldBe listOf(
                    "throws IllegalStateException",
                    "throws IllegalStateException: \"x\"",
                    "throws exactly IllegalStateException",
                )
            }
        }
    }
})
