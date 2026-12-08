package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.SpecRun
import io.kotest.core.test.TestType

// Исключение KT-TEST-6: отчёт прогона спеки переводится в сравнимый вид — списки имён, результатов и кадров.

internal fun SpecRun.getTestNames(): List<String> = tests.map { test -> test.name }

internal fun SpecRun.getTestSuccesses(): List<Boolean> = tests.map { test -> test.result.isSuccess }

internal fun SpecRun.getLeafNames(): List<String> =
    tests.filter { test -> test.type == TestType.Test }.map { test -> test.name }

internal fun SpecRun.getLeafFailures(): List<Boolean> =
    tests.filter { test -> test.type == TestType.Test }.map { test -> test.result.isErrorOrFailure }

internal fun SpecRun.getLeafFirstFrames(): List<String?> =
    tests.filter { test -> test.type == TestType.Test }.map { test -> test.firstFrame() }

internal fun SpecRun.getChildNames(path: List<String>): List<String> = childrenOf(path).map { test -> test.name }

internal fun SpecRun.getChildSuccesses(path: List<String>): List<Boolean> =
    childrenOf(path).map { test -> test.result.isSuccess }

internal fun SpecRun.getChildFailures(path: List<String>): List<Boolean> =
    childrenOf(path).map { test -> test.result.isFailure }

internal fun SpecRun.getChildIgnoredFlags(path: List<String>): List<Boolean> =
    childrenOf(path).map { test -> test.result.isIgnored }

internal fun SpecRun.getChildEnabledFlags(path: List<String>): List<Boolean?> =
    childrenOf(path).map { test -> test.config?.enabled }

internal fun SpecRun.getChildBlockingFlags(path: List<String>): List<Boolean?> =
    childrenOf(path).map { test -> test.config?.blockingTest }

internal fun SpecRun.getChildFirstFrames(path: List<String>): List<String?> =
    childrenOf(path).map { test -> test.firstFrame() }

internal fun SpecRun.getChildSnapshots(path: List<String>): List<String> =
    childrenOf(path).map { test -> "${test.name} ${test.result.isSuccess} ${test.type} ${test.prefix}" }

internal fun List<SpecRun>.getChildSnapshots(path: List<String>): List<String> =
    flatMap { run -> run.getChildSnapshots(path) }
