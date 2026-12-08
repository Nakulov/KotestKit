package io.github.nakulov.kotestkit.readme

import kotlinx.serialization.modules.SerializersModule
import java.math.BigDecimal

val appModule: SerializersModule = SerializersModule { contextual(BigDecimal::class, BigDecimalSerializer) }
