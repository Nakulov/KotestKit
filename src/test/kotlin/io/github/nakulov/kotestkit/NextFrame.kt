package io.github.nakulov.kotestkit

// Исключение KT-TEST-6: ожидаемый кадр — файл спеки и номер строки после вызова, литерал ломался бы от каждой правки.
// Кадры стека: сама функция и вызвавшая её лямбда.
internal fun nextFrame(fileName: String): String = "$fileName:${Throwable(message = "x").stackTrace[1].lineNumber + 1}"
