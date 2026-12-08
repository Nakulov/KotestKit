package io.github.nakulov.kotestkit.readme

import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class PaymentDto(
    @SerialName("id")
    val id: Long,
    @SerialName("amount")
    @Contextual
    val amount: BigDecimal,
)
