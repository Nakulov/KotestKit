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

class ShouldThrowTestOptionsSpec : BehaviorSpec({
    given(name = "options.name и blockingTest доходят до Kotest, тест один и успешный") {
        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException>(options = makeThrowTestOptions(name = "0")) {
                    error(message = "x")
                }
                shouldThrowWithMessageTest<IllegalStateException>(
                    message = "x",
                    options = makeThrowTestOptions(name = "1"),
                ) { error(message = "x") }
                shouldThrowExactlyTest<IllegalStateException>(options = makeThrowTestOptions(name = "2")) {
                    error(message = "x")
                }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf("0", "1", "2")
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 3) { true }
                run.tests.map { test -> test.config?.blockingTest } shouldBe List(size = 3) { true }
                run.tests.map { test -> test.config?.coroutineTestScope } shouldBe List(size = 3) { null }
                run.tests.map { test -> test.config?.coroutineDebugProbes } shouldBe List(size = 3) { null }
            }
        }
    }

    given(name = "TestOptions без имени оставляет имя по умолчанию") {
        val options = TestOptions(config = TestConfig(blockingTest = true))

        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException>(options = options) { error(message = "x") }
                shouldThrowWithMessageTest<IllegalStateException>(message = "x", options = options) {
                    error(message = "x")
                }
                shouldThrowExactlyTest<IllegalStateException>(options = options) { error(message = "x") }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf(
                    "throws IllegalStateException",
                    "throws IllegalStateException: \"x\"",
                    "throws exactly IllegalStateException",
                )
                run.tests.map { test -> test.config?.blockingTest } shouldBe List(size = 3) { true }
            }
        }
    }

    given(name = "coroutineTestScope доходит до Kotest как написан") {
        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException>(
                    options = TestOptions(config = TestConfig(coroutineTestScope = true)),
                ) { error(message = "x") }
            }

            then {
                val config = run.tests.single().config
                config?.coroutineTestScope shouldBe true
                config?.blockingTest shouldBe null
                config?.coroutineDebugProbes shouldBe null
            }
        }
    }

    given(name = "все настройки options доходят до Kotest как написаны") {
        val tag = NamedTag(name = "tag")
        val enabledIf: EnabledIf = { true }
        val enabledOrReasonIf: EnabledOrReasonIf = { Enabled.enabled }

        `when` {
            val run = runStringSpec {
                shouldThrowTest<IllegalStateException>(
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
                ) { error(message = "x") }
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
                shouldThrowTest<IllegalStateException>(
                    options = TestOptions(config = TestConfig(enabled = false)),
                ) { error(message = "x") }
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
                shouldThrowTest<IllegalStateException>(
                    options = TestOptions(config = TestConfig(extensions = listOf(extension))),
                ) { error(message = "x") }
            }

            then {
                run.tests.single().config?.extensions shouldBe listOf(extension)
                calls.get() shouldBe 1
            }
        }
    }
})
