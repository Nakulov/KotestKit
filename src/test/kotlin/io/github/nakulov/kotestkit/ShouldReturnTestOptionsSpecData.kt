package io.github.nakulov.kotestkit

import io.kotest.core.test.config.TestConfig

fun makeReturnTestOptions(name: String): TestOptions {
    return TestOptions(name = name, config = TestConfig(blockingTest = true))
}
