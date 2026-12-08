package io.github.nakulov.kotestkit.readme

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class UserSamplesSpec : BehaviorSpec({
    withJson {
        shouldRoundTripTest<UserDto>(resource = "dto/user/full.json")
        shouldRoundTripTest<UserDto>(resource = "dto/user/without_nickname.json")
    }
})
