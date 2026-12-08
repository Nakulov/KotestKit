package io.github.nakulov.kotestkit.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SizeDto(
    @SerialName("width")
    val width: Float,
)
