package io.github.nakulov.kotestkit.readme

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.json.Json

class PaymentDtoSpec : BehaviorSpec({
    withJson(Json(DefaultTestJson) { serializersModule = appModule }) {
        shouldDecodeTest(
            resource = "dto/payment/card.json",
            expected = PaymentDto(id = 7, amount = "199.90".toBigDecimal()),
        )
        shouldEncodeTest(
            value = PaymentDto(id = 7, amount = "199.90".toBigDecimal()),
            resource = "dto/payment/card.json",
        )
    }
})
