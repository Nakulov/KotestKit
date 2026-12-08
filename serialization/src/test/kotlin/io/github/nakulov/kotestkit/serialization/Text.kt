package io.github.nakulov.kotestkit.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Text")
internal data class Text(
    @SerialName("text")
    val text: String,
    @SerialName("bold")
    val bold: Boolean = false,
) : Component
