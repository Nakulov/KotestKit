@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.StringSpec
import io.kotest.core.test.TestType
import io.kotest.core.test.config.TestConfig
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.hours

class ShouldThrowTestExtSpec : StringSpec({
    "StringSpec, без options: каждый вызов регистрирует один успешный тест с именем по умолчанию" {
        val run = runStringSpec {
            shouldThrowTest<IllegalStateException> { error("x") }
            shouldThrowWithMessageTest<IllegalStateException>("x") { error("x") }
            shouldThrowExactlyTest<IllegalStateException> { error("x") }
        }

        run.tests.map { it.name } shouldBe listOf(
            "throws IllegalStateException",
            "throws IllegalStateException: \"x\"",
            "throws exactly IllegalStateException",
        )
        run.tests.map { it.result.isSuccess } shouldBe List(3) { true }
    }

    "BehaviorSpec, без options: каждый вызов регистрирует один успешный тест" {
        val run = runBehaviorSpec {
            shouldThrowTest<IllegalStateException> { error("x") }
            shouldThrowWithMessageTest<IllegalStateException>("x") { error("x") }
            shouldThrowExactlyTest<IllegalStateException> { error("x") }
        }

        run.tests.map { it.result.isSuccess } shouldBe List(3) { true }
    }

    "StringSpec: тест падает, если исключения нет" {
        val run = runStringSpec {
            shouldThrowTest<IllegalStateException> { }
            shouldThrowWithMessageTest<IllegalStateException>("x") { }
            shouldThrowExactlyTest<IllegalStateException> { }
        }

        run.tests.map { it.result.isFailure } shouldBe List(3) { true }
    }

    "BehaviorSpec: тест падает, если исключения нет" {
        val run = runBehaviorSpec {
            shouldThrowTest<IllegalStateException> { }
        }

        run.tests.single().result.isFailure shouldBe true
    }

    "withGivens: shouldThrowTest и shouldThrowWithMessageTest роняют конечные тесты, а не контейнер, когда блок не бросает" {
        val run = runBehaviorSpec {
            withGivens(nameFn = { "c" }, case(1)) { _ ->
                shouldThrowTest<IllegalStateException> { }
                shouldThrowWithMessageTest<IllegalStateException>("x") { }
            }
        }

        run.childrenOf(listOf("c")).map { it.result.isFailure } shouldBe listOf(true, true)
        run.tests.single { it.path == listOf("c") }.result.isSuccess shouldBe true
    }

    "имя по умолчанию: сообщение показывается как значение и обрезается по лимиту" {
        val message = "m".repeat(100)

        val run = runStringSpec {
            shouldThrowWithMessageTest<IllegalStateException>("boom") { error("boom") }
            shouldThrowWithMessageTest<IllegalStateException>("") { error("") }
            shouldThrowWithMessageTest<IllegalStateException>(message) { error(message) }
        }

        run.tests.map { it.name } shouldBe listOf(
            "throws IllegalStateException: \"boom\"",
            "throws IllegalStateException: <empty string>",
            "throws IllegalStateException: \"${"m".repeat(39)}…",
        )
    }

    "брошен другой тип, блок в одну строку: строка броска есть в cause" {
        val lines = mutableListOf<Int>()

        val run = runBehaviorSpec {
            lines += nextLine()
            shouldThrowTest<IllegalStateException> { throw Exception("x") }
            lines += nextLine()
            shouldThrowExactlyTest<IllegalStateException>(TestOptions("exactly")) { throw Exception("x") }
            Given("g") {
                lines += nextLine()
                shouldThrowTest<IllegalStateException> { throw Exception("x") }
                lines += nextLine()
                shouldThrowExactlyTest<IllegalStateException>(TestOptions("exactly")) { throw Exception("x") }
            }
        }

        val frames = run.tests.filter { it.type == TestType.Test }.map { test ->
            test.result.errorOrNull?.cause?.stackTrace?.first()?.let { "${it.fileName}:${it.lineNumber}" }
        }
        frames shouldBe lines.map { "$SPEC_FILE:$it" }
    }

    "блок бросил AssertionError: настоящая строка в блоке идёт первой" {
        val lines = mutableListOf<Int>()

        val run = runStringSpec {
            shouldThrowTest<IllegalStateException> {
                lines += nextLine()
                1 shouldBe 2
            }
        }

        val frame = run.tests.single().result.errorOrNull?.stackTrace?.first()
        "${frame?.fileName}:${frame?.lineNumber}" shouldBe "$SPEC_FILE:${lines.single()}"
    }

    "корень: testCoroutineScheduler работает при coroutineTestScope = true" {
        val options = TestOptions(config = TestConfig(coroutineTestScope = true))
        val times = mutableListOf<Long>()

        val run = runStringSpec {
            shouldThrowTest<IllegalStateException>(options) {
                delay(1.hours)
                times += testCoroutineScheduler.currentTime
                error("x")
            }
            shouldThrowWithMessageTest<IllegalStateException>("x", options) {
                delay(1.hours)
                times += testCoroutineScheduler.currentTime
                error("x")
            }
            shouldThrowExactlyTest<IllegalStateException>(options) {
                delay(1.hours)
                times += testCoroutineScheduler.currentTime
                error("x")
            }
        }

        run.tests.map { it.result.isSuccess } shouldBe List(3) { true }
        times shouldBe List(3) { 1.hours.inWholeMilliseconds }
    }
})

private const val SPEC_FILE = "ShouldThrowTestExtSpec.kt"
