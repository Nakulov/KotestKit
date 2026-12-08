package io.github.nakulov.kotestkit.serialization

/** Классы модуля на пути от вызова до регистрации. */
private val LIBRARY_CLASSES = setOf(
    "io.github.nakulov.kotestkit.serialization.CallSiteKt",
    "io.github.nakulov.kotestkit.serialization.JsonTestKt",
    "io.github.nakulov.kotestkit.serialization.JsonTestScope",
)

/** `72#1:132,3` из раздела KotlinDebug: строки 132–134 класса — встроенный код вызова со строки 72. */
private val KOTLIN_DEBUG_LINE = Regex(
    pattern = """(?<inputStart>\d+)#\d+(?:,(?<repeat>\d+))?:(?<outputStart>\d+)(?:,(?<increment>\d+))?""",
)

/**
 * Первый кадр вне модуля. Вызывать при регистрации, пока в стеке есть вызов из спеки.
 *
 * Вызовы `shouldDecodeTest`, `shouldEncodeTest` и `shouldRoundTripTest` встраиваются (`inline`), и у их кода в классе
 * спеки синтетические номера строк за концом файла. Строку вызова восстанавливает раздел KotlinDebug из SMAP класса.
 */
internal fun callSite(): StackTraceElement {
    val frame = StackWalker.getInstance().walk { frames ->
        frames.filter { stackFrame -> stackFrame.className.substringBefore(delimiter = '$') !in LIBRARY_CLASSES }
            .findFirst()
            .get()
            .toStackTraceElement()
    }
    val line = callerLine(frame) ?: return frame
    return StackTraceElement(
        frame.className,
        frame.methodName,
        frame.fileName,
        line,
    )
}

private fun callerLine(frame: StackTraceElement): Int? {
    val classPath = frame.className.replace(oldChar = '.', newChar = '/') + ".class"
    val classFile = Thread.currentThread()
        .contextClassLoader
        .getResourceAsStream(classPath) ?: return null
    val section = classFile.use { stream -> stream.readBytes().decodeToString() }
        .substringAfter(delimiter = "*S KotlinDebug", missingDelimiterValue = "")
        .substringAfter(delimiter = "*L\n")
        .substringBefore(delimiter = "*E")
    return section.lineSequence()
        .firstNotNullOfOrNull { entry -> KOTLIN_DEBUG_LINE.matchEntire(entry.trim())?.inputLine(frame.lineNumber) }
}

/** Строка исходника для строки класса [outputLine] по правилам JSR-45, `null`, если запись её не покрывает. */
private fun MatchResult.inputLine(outputLine: Int): Int? {
    val inputStart = checkNotNull(numberOf(group = "inputStart"))
    val outputStart = checkNotNull(numberOf(group = "outputStart"))
    val repeat = numberOf(group = "repeat") ?: 1
    val step = numberOf(group = "increment") ?: 1
    val offset = outputLine - outputStart
    return if (offset in 0 until repeat * step) inputStart + offset / step else null
}

/** Число из именованной группы; `null` у необязательной группы без совпадения. */
private fun MatchResult.numberOf(group: String): Int? = groups[group]?.value?.toInt()
