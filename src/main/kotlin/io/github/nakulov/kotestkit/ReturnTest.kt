package io.github.nakulov.kotestkit

import io.kotest.core.spec.TestDefinition
import io.kotest.core.test.TestScope
import io.kotest.matchers.shouldBe

/** Тест на возвращаемое значение. [inputs] нужны только для имени: [test] уже держит их в замыкании. */
internal fun <Output> returnTest(
    expected: Output,
    options: TestOptions,
    vararg inputs: Any?,
    test: suspend TestScope.() -> Output,
): TestDefinition {
    val site = callSite()
    return leafTest(options, { returnTestName(expected, *inputs) }) {
        checkResult(
            test(),
            expected,
            site,
        )
    }
}

/** Имя по умолчанию: `expected 3`, `"ab" -> 99`, `("a", 1, <null>) -> 0`. */
private fun returnTestName(expected: Any?, vararg inputs: Any?): String {
    val shown = displayValue(expected)
    return when (inputs.size) {
        0 -> "expected $shown"

        1 -> "${displayValue(inputs.single())} -> $shown"

        else -> inputs.joinToString(separator = ", ", prefix = "(", postfix = ") -> $shown") { input ->
            displayValue(input)
        }
    }
}

/** Ставит место вызова первым в стек только при несовпадении: падения блока автора и так ведут к своей строке. */
private fun <Output> checkResult(
    actual: Output,
    expected: Output,
    site: StackTraceElement,
) {
    try {
        actual shouldBe expected
    } catch (e: AssertionError) {
        e.stackTrace = arrayOf(site) + e.stackTrace
        throw e
    }
}
