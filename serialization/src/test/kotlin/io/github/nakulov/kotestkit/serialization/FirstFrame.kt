package io.github.nakulov.kotestkit.serialization

import io.github.nakulov.kotestkit.testing.RanTest

// Исключение KT-TEST-6: кадр стека Kotest переводится в сравнимый вид «файл:строка».
internal fun RanTest.firstFrame(): String? =
    result.errorOrNull?.stackTrace?.first()?.let { frame -> "${frame.fileName}:${frame.lineNumber}" }
