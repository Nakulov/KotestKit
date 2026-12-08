package io.github.nakulov.kotestkit

import io.kotest.core.spec.style.scopes.ContainerScope
import io.kotest.core.test.TestScope

suspend fun <Output> ContainerScope.shouldReturnTest(
    expected: Output,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.() -> Output,
) {
    registerTest(returnTest(expected, options) { block() })
}

suspend fun <Output, Input> ContainerScope.shouldReturnTest(
    expected: Output,
    input: Input,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input,
    ) { block(input) }
    registerTest(test)
}

suspend fun <Output, Input1, Input2> ContainerScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input1,
        input2,
    ) { block(input1, input2) }
    registerTest(test)
}

// Перегрузка по числу входов: каждый вход — отдельный параметр.
@Suppress("LongParameterList")
suspend fun <Output, Input1, Input2, Input3> ContainerScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input1,
        input2,
        input3,
    ) {
        block(
            input1,
            input2,
            input3,
        )
    }
    registerTest(test)
}

// Перегрузка по числу входов: каждый вход — отдельный параметр.
@Suppress("LongParameterList")
suspend fun <Output, Input1, Input2, Input3, Input4> ContainerScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input1,
        input2,
        input3,
        input4,
    ) {
        block(
            input1,
            input2,
            input3,
            input4,
        )
    }
    registerTest(test)
}

// Перегрузка по числу входов: каждый вход — отдельный параметр.
@Suppress("LongParameterList")
suspend fun <Output, Input1, Input2, Input3, Input4, Input5> ContainerScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    input5: Input5,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4, Input5) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input1,
        input2,
        input3,
        input4,
        input5,
    ) {
        block(
            input1,
            input2,
            input3,
            input4,
            input5,
        )
    }
    registerTest(test)
}

// Перегрузка по числу входов: каждый вход — отдельный параметр.
@Suppress("LongParameterList")
suspend fun <Output, Input1, Input2, Input3, Input4, Input5, Input6> ContainerScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    input5: Input5,
    input6: Input6,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4, Input5, Input6) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input1,
        input2,
        input3,
        input4,
        input5,
        input6,
    ) {
        block(
            input1,
            input2,
            input3,
            input4,
            input5,
            input6,
        )
    }
    registerTest(test)
}

// Перегрузка по числу входов: каждый вход — отдельный параметр.
@Suppress("LongParameterList")
suspend fun <Output, Input1, Input2, Input3, Input4, Input5, Input6, Input7> ContainerScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    input5: Input5,
    input6: Input6,
    input7: Input7,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4, Input5, Input6, Input7) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input1,
        input2,
        input3,
        input4,
        input5,
        input6,
        input7,
    ) {
        block(
            input1,
            input2,
            input3,
            input4,
            input5,
            input6,
            input7,
        )
    }
    registerTest(test)
}

// Перегрузка по числу входов: каждый вход — отдельный параметр.
@Suppress("LongParameterList")
suspend fun <Output, Input1, Input2, Input3, Input4, Input5, Input6, Input7, Input8> ContainerScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    input5: Input5,
    input6: Input6,
    input7: Input7,
    input8: Input8,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4, Input5, Input6, Input7, Input8) -> Output,
) {
    val test = returnTest(
        expected,
        options,
        input1,
        input2,
        input3,
        input4,
        input5,
        input6,
        input7,
        input8,
    ) {
        block(
            input1,
            input2,
            input3,
            input4,
            input5,
            input6,
            input7,
            input8,
        )
    }
    registerTest(test)
}
