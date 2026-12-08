package io.github.nakulov.kotestkit

import io.kotest.core.spec.style.scopes.ContainerScope
import io.kotest.core.test.TestScope

suspend inline fun <reified T : Throwable> ContainerScope.shouldThrowTest(
    options: TestOptions = TestOptions(),
    noinline block: suspend TestScope.() -> Any?,
) {
    registerTest(throwsTest<T>(options, block))
}

suspend inline fun <reified T : Throwable> ContainerScope.shouldThrowWithMessageTest(
    message: String,
    options: TestOptions = TestOptions(),
    noinline block: suspend TestScope.() -> Any?,
) {
    registerTest(
        throwsWithMessageTest<T>(
            message,
            options,
            block,
        ),
    )
}

suspend inline fun <reified T : Throwable> ContainerScope.shouldThrowExactlyTest(
    options: TestOptions = TestOptions(),
    noinline block: suspend TestScope.() -> Any?,
) {
    registerTest(throwsExactlyTest<T>(options, block))
}
