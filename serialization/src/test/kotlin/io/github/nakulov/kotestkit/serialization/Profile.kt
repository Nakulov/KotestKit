package io.github.nakulov.kotestkit.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class Profile(
    @SerialName("city")
    val city: String,
)
