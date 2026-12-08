package io.github.nakulov.kotestkit.readme

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class UserDtoSpec : BehaviorSpec({
    withJson {
        shouldDecodeTest(
            resource = "dto/user/full.json",
            expected = UserDto(id = 1, name = "Аня", nickname = "anya"),
        )
        shouldDecodeTest(
            resource = "dto/user/without_nickname.json",
            expected = UserDto(id = 1, name = "Аня"),
        )
        shouldEncodeTest(
            value = UserDto(id = 1, name = "Аня", nickname = "anya"),
            resource = "dto/user/full.json",
        )
    }
})
