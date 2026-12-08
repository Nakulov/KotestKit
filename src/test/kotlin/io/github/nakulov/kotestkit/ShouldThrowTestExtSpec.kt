@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.test.TestType
import io.kotest.core.test.config.TestConfig
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.hours

class ShouldThrowTestExtSpec : BehaviorSpec({
    given(name = "StringSpec, без options: каждый вызов регистрирует один успешный тест с именем по умолчанию") {
        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException> { error(message = "x") }
                shouldThrowWithMessageTest<IllegalStateException>(message = "x") { error(message = "x") }
                shouldThrowExactlyTest<IllegalStateException> { error(message = "x") }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf(
                    "throws IllegalStateException",
                    "throws IllegalStateException: \"x\"",
                    "throws exactly IllegalStateException",
                )
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 3) { true }
            }
        }
    }

    given(name = "BehaviorSpec, без options: каждый вызов регистрирует один успешный тест") {
        `when` {
            val run = runBehaviorSpec {
                shouldThrowTest<IllegalStateException> { error(message = "x") }
                shouldThrowWithMessageTest<IllegalStateException>(message = "x") { error(message = "x") }
                shouldThrowExactlyTest<IllegalStateException> { error(message = "x") }
            }

            then {
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 3) { true }
            }
        }
    }

    given(name = "StringSpec: тест падает, если исключения нет") {
        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException> { }
                shouldThrowWithMessageTest<IllegalStateException>(message = "x") { }
                shouldThrowExactlyTest<IllegalStateException> { }
            }

            then {
                run.tests.map { test -> test.result.isFailure } shouldBe List(size = 3) { true }
            }
        }
    }

    given(name = "BehaviorSpec: тест падает, если исключения нет") {
        `when` {
            val run = runBehaviorSpec {
                shouldThrowTest<IllegalStateException> { }
            }

            then {
                run.tests.single().result.isFailure shouldBe true
            }
        }
    }

    given(name = "withGivens: shouldThrow*Test роняют конечные тесты, а не контейнер, когда блок не бросает") {
        `when` {
            val run = runBehaviorSpec {
                withGivens(nameFn = { "c" }, case(arg1 = 1)) { _ ->
                    shouldThrowTest<IllegalStateException> { }
                    shouldThrowWithMessageTest<IllegalStateException>(message = "x") { }
                }
            }

            then {
                run.childrenOf(listOf(element = "c")).map { test -> test.result.isFailure } shouldBe listOf(true, true)
                run.tests.single { test -> test.path == listOf(element = "c") }.result.isSuccess shouldBe true
            }
        }
    }

    given(name = "имя по умолчанию: сообщение показывается как значение и обрезается по лимиту") {
        val message = "m".repeat(n = 100)

        `when` {
            val run = runStringSpec {
                shouldThrowWithMessageTest<IllegalStateException>(message = "boom") { error(message = "boom") }
                shouldThrowWithMessageTest<IllegalStateException>(message = "") { error(message = "") }
                shouldThrowWithMessageTest<IllegalStateException>(message = message) { error(message = message) }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf(
                    "throws IllegalStateException: \"boom\"",
                    "throws IllegalStateException: <empty string>",
                    "throws IllegalStateException: \"${"m".repeat(n = 39)}…",
                )
            }
        }
    }

    given(name = "брошен другой тип, блок в одну строку: строка броска есть в cause") {
        val lines = mutableListOf<Int>()
        val opt = TestOptions(name = "exactly")

        `when` {
            val run = runBehaviorSpec {
                lines += nextLine()
                shouldThrowTest<IllegalStateException> { throw IllegalArgumentException(/* s = */ "x") }
                lines += nextLine()
                shouldThrowExactlyTest<IllegalStateException>(opt) { throw IllegalArgumentException(/* s = */ "x") }
                Given(name = "g") {
                    lines += nextLine()
                    shouldThrowTest<IllegalStateException> { throw IllegalArgumentException(/* s = */ "x") }
                    lines += nextLine()
                    shouldThrowExactlyTest<IllegalStateException>(opt) { throw IllegalArgumentException(/* s = */ "x") }
                }
            }

            then {
                val frames = run.tests.filter { test -> test.type == TestType.Test }.map { test ->
                    test.result.errorOrNull?.cause?.stackTrace?.first()?.let { frame ->
                        "${frame.fileName}:${frame.lineNumber}"
                    }
                }
                frames shouldBe lines.map { line -> "$SPEC_FILE:$line" }
            }
        }
    }

    given(name = "блок бросил AssertionError: настоящая строка в блоке идёт первой") {
        val lines = mutableListOf<Int>()

        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException> {
                    lines += nextLine()
                    1 shouldBe 2
                }
            }

            then {
                val frame = run.tests.single().result.errorOrNull?.stackTrace?.first()
                "${frame?.fileName}:${frame?.lineNumber}" shouldBe "$SPEC_FILE:${lines.single()}"
            }
        }
    }

    given(name = "корень: testCoroutineScheduler работает при coroutineTestScope = true") {
        val options = TestOptions(config = TestConfig(coroutineTestScope = true))
        val times = mutableListOf<Long>()

        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException>(options) {
                    delay(1.hours)
                    times += testCoroutineScheduler.currentTime
                    error(message = "x")
                }
                shouldThrowWithMessageTest<IllegalStateException>(message = "x", options = options) {
                    delay(1.hours)
                    times += testCoroutineScheduler.currentTime
                    error(message = "x")
                }
                shouldThrowExactlyTest<IllegalStateException>(options) {
                    delay(1.hours)
                    times += testCoroutineScheduler.currentTime
                    error(message = "x")
                }
            }

            then {
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 3) { true }
                times shouldBe List(size = 3) { 1.hours.inWholeMilliseconds }
            }
        }
    }
})

private const val SPEC_FILE = "ShouldThrowTestExtSpec.kt"
