package io.github.nakulov.kotestkit

import io.kotest.core.test.TestScope

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter")
fun <T : Throwable> TestScope.shouldThrowTest(
    options: TestOptions = TestOptions(),
    block: suspend TestScope.() -> Any?,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter")
fun <T : Throwable> TestScope.shouldThrowWithMessageTest(
    message: String,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.() -> Any?,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter")
fun <T : Throwable> TestScope.shouldThrowExactlyTest(
    options: TestOptions = TestOptions(),
    block: suspend TestScope.() -> Any?,
): Unit = error(message = "unreachable")
