package io.github.nakulov.kotestkit.serialization

// Исключение KT-TEST-6: ожидаемая строка вызова — номер строки спеки, литерал ломался бы от каждой правки файла.
// Кадры стека: сама функция и вызвавшая её лямбда.
internal fun nextLine(): Int = Throwable(message = "x").stackTrace[1].lineNumber + 1
