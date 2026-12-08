package io.github.nakulov.kotestkit.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TagsDto(
    @SerialName("tags")
    val tags: Set<String>,
)
