package io.github.nakulov.kotestkit

import io.kotest.core.test.TestScope

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter")
fun <Output> TestScope.shouldReturnTest(
    expected: Output,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.() -> Output,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter")
fun <Output, Input> TestScope.shouldReturnTest(
    expected: Output,
    input: Input,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input) -> Output,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter")
fun <Output, Input1, Input2> TestScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2) -> Output,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter", "LongParameterList")
fun <Output, Input1, Input2, Input3> TestScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3) -> Output,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter", "LongParameterList")
fun <Output, Input1, Input2, Input3, Input4> TestScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4) -> Output,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter", "LongParameterList")
fun <Output, Input1, Input2, Input3, Input4, Input5> TestScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    input5: Input5,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4, Input5) -> Output,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter", "LongParameterList")
fun <Output, Input1, Input2, Input3, Input4, Input5, Input6> TestScope.shouldReturnTest(
    expected: Output,
    input1: Input1,
    input2: Input2,
    input3: Input3,
    input4: Input4,
    input5: Input5,
    input6: Input6,
    options: TestOptions = TestOptions(),
    block: suspend TestScope.(Input1, Input2, Input3, Input4, Input5, Input6) -> Output,
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter", "LongParameterList")
fun <Output, Input1, Input2, Input3, Input4, Input5, Input6, Input7> TestScope.shouldReturnTest(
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
): Unit = error(message = "unreachable")

// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.
@Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
@Suppress("UnusedParameter", "LongParameterList")
fun <Output, Input1, Input2, Input3, Input4, Input5, Input6, Input7, Input8> TestScope.shouldReturnTest(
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
): Unit = error(message = "unreachable")
