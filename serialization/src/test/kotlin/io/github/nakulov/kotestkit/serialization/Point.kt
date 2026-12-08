package io.github.nakulov.kotestkit.serialization

/** Класс без `@Serializable`: правило записи — только явный сериализатор. */
internal data class Point(
    val x: Int,
    val y: Int,
)
