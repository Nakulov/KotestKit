package io.github.nakulov.kotestkit.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// nickname без `= null`: см. «Обзор решения», отступление от KT-CLASS-7
@Serializable
internal data class UserDto(
    @SerialName("id")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("nickname")
    val nickname: String?,
    @SerialName("role")
    val role: Role = Role.USER,
    @SerialName("profile")
    val profile: Profile? = null,
)
