package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.NamedTag
import io.kotest.core.extensions.TestCaseExtension
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.test.Enabled
import io.kotest.core.test.EnabledIf
import io.kotest.core.test.EnabledOrReasonIf
import io.kotest.core.test.TestCase
import io.kotest.core.test.TestCaseSeverityLevel
import io.kotest.core.test.config.TestConfig
import io.kotest.engine.test.TestResult
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class ShouldReturnTestOptionsSpec : BehaviorSpec({
    given(name = "StringSpec, 0–8 входов: options.name и blockingTest доходят до Kotest, тест один и успешный") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0, options = makeReturnTestOptions(name = "0")) { 0 }
                shouldReturnTest(expected = 1, input = 1, options = makeReturnTestOptions(name = "1")) { a -> a }
                shouldReturnTest(
                    expected = 2,
                    input1 = 1,
                    input2 = 1,
                    options = makeReturnTestOptions(name = "2"),
                ) { a, b -> a + b }
                shouldReturnTest(
                    expected = 3,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    options = makeReturnTestOptions(name = "3"),
                ) { a, b, c -> a + b + c }
                shouldReturnTest(
                    expected = 4,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    options = makeReturnTestOptions(name = "4"),
                ) { a, b, c, d -> a + b + c + d }
                shouldReturnTest(
                    expected = 5,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    options = makeReturnTestOptions(name = "5"),
                ) { a, b, c, d, e -> a + b + c + d + e }
                shouldReturnTest(
                    expected = 6,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                    options = makeReturnTestOptions(name = "6"),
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
                    options = makeReturnTestOptions(name = "7"),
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
                    options = makeReturnTestOptions(name = "8"),
                ) { a, b, c, d, e, f, g, h -> a + b + c + d + e + f + g + h }
            }

            then {
                run.tests.map { test -> test.name } shouldBe List(size = 9) { index -> "$index" }
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 9) { true }
                run.tests.map { test -> test.config?.blockingTest } shouldBe List(size = 9) { true }
                run.tests.map { test -> test.config?.coroutineTestScope } shouldBe List(size = 9) { null }
                run.tests.map { test -> test.config?.coroutineDebugProbes } shouldBe List(size = 9) { null }
            }
        }
    }

    given(name = "0–8 входов: coroutineTestScope доходит до Kotest как написан") {
        val options = TestOptions(config = TestConfig(coroutineTestScope = true))

        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0, options = options) { 0 }
                shouldReturnTest(expected = 1, input = 1, options = options) { _ -> 1 }
                shouldReturnTest(expected = 2, input1 = 1, input2 = 1, options = options) { _, _ -> 2 }
                shouldReturnTest(
                    expected = 3,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    options = options,
                ) { _, _, _ -> 3 }
                shouldReturnTest(
                    expected = 4,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    options = options,
                ) { _, _, _, _ -> 4 }
                shouldReturnTest(
                    expected = 5,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    options = options,
                ) { _, _, _, _, _ -> 5 }
                shouldReturnTest(
                    expected = 6,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                    options = options,
                ) { _, _, _, _, _, _ -> 6 }
                shouldReturnTest(
                    expected = 7,
                    input1 = 1,
                    input2 = 1,
                    input3 = 1,
                    input4 = 1,
                    input5 = 1,
                    input6 = 1,
                    input7 = 1,
                    options = options,
                ) { _, _, _, _, _, _, _ -> 7 }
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
                    options = options,
                ) { _, _, _, _, _, _, _, _ -> 8 }
            }

            then {
                run.tests.map { test -> test.config?.coroutineTestScope } shouldBe List(size = 9) { true }
                run.tests.map { test -> test.config?.blockingTest } shouldBe List(size = 9) { null }
                run.tests.map { test -> test.config?.coroutineDebugProbes } shouldBe List(size = 9) { null }
            }
        }
    }

    given(name = "все настройки options доходят до Kotest как написаны") {
        val tag = NamedTag(name = "tag")
        val enabledIf: EnabledIf = { true }
        val enabledOrReasonIf: EnabledOrReasonIf = { Enabled.enabled }

        `when` {
            val run = runStringSpec {
                shouldReturnTest(
                    expected = 3,
                    input = 1,
                    options = TestOptions(
                        name = "name",
                        config = TestConfig(
                            enabled = true,
                            invocations = 2,
                            tags = setOf(tag),
                            timeout = 1.minutes,
                            enabledIf = enabledIf,
                            invocationTimeout = 30.seconds,
                            severity = TestCaseSeverityLevel.CRITICAL,
                            enabledOrReasonIf = enabledOrReasonIf,
                        ),
                    ),
                ) { input -> input + 2 }
            }

            then {
                val test = run.tests.single()
                val config = test.config.shouldNotBeNull()
                test.name shouldBe "name"
                config.enabled shouldBe true
                config.invocations shouldBe 2
                config.tags shouldBe setOf(tag)
                config.timeout shouldBe 1.minutes
                config.enabledIf shouldBeSameInstanceAs enabledIf
                config.invocationTimeout shouldBe 30.seconds
                config.severity shouldBe TestCaseSeverityLevel.CRITICAL
                config.enabledOrReasonIf shouldBeSameInstanceAs enabledOrReasonIf
            }
        }
    }

    given(name = "enabled = false отключает тест") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(
                    expected = 3,
                    input = 1,
                    options = TestOptions(config = TestConfig(enabled = false)),
                ) { input -> input + 2 }
            }

            then {
                val test = run.tests.single()
                test.config?.enabled shouldBe false
                test.result.isIgnored shouldBe true
            }
        }
    }

    given(name = "расширение из extensions вызывается") {
        val calls = AtomicInteger()
        val extension = object : TestCaseExtension {
            override suspend fun intercept(testCase: TestCase, execute: suspend (TestCase) -> TestResult): TestResult {
                calls.incrementAndGet()
                return execute(testCase)
            }
        }

        `when` {
            val run = runStringSpec {
                shouldReturnTest(
                    expected = 3,
                    input = 1,
                    options = TestOptions(config = TestConfig(extensions = listOf(extension))),
                ) { input -> input + 2 }
            }

            then {
                run.tests.single().config?.extensions shouldBe listOf(extension)
                calls.get() shouldBe 1
            }
        }
    }
})
