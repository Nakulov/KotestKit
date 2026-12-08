package io.github.nakulov.kotestkit.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal enum class Role {
    @SerialName("USER")
    USER,

    @SerialName("ADMIN")
    ADMIN,
}
