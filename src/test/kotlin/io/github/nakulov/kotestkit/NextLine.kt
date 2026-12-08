package io.github.nakulov.kotestkit

// Исключение KT-TEST-6: ожидаемая строка вызова — номер строки спеки, литерал ломался бы от каждой правки файла.
/** Номер строки, следующей за вызовом. Кадры: сама функция, вызвавшая лямбда. */
internal fun nextLine(): Int = Throwable(message = "x").stackTrace[1].lineNumber + 1
