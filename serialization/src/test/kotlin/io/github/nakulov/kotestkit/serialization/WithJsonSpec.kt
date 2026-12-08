package io.github.nakulov.kotestkit.serialization

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.json.Json

class WithJsonSpec : BehaviorSpec({
    given(name = "withJson сам тест не создаёт: тесты группы регистрируются в корне спеки") {
        `when` {
            val run = runBehaviorSpec {
                withJson { }
                withJson {
                    shouldDecodeTest(
                        resource = "dto/user/new_server_fields.json",
                        expected = UserDto(id = 1, name = "Аня", nickname = null),
                    )
                }
            }
            then {
                run.tests.single().path shouldBe listOf(element = "dto/user/new_server_fields.json -> UserDto")
            }
        }
    }

    given(name = "withJson(json): тесты группы используют переданный Json") {
        `when` {
            val run = runBehaviorSpec {
                withJson(Json) {
                    shouldDecodeTest(
                        resource = "dto/user/new_server_fields.json",
                        expected = UserDto(id = 1, name = "Аня", nickname = null),
                    )
                }
            }
            then {
                run.tests.single().result.errorOrNull?.message shouldContain
                    "does not contain element with name 'OWNER' at path $.role"
            }
        }
    }

    given(name = "Json(DefaultTestJson) { ... } сохраняет флаги по умолчанию") {
        `when` {
            val run = runBehaviorSpec {
                withJson(Json(DefaultTestJson) { }) {
                    shouldDecodeTest(
                        resource = "dto/user/new_server_fields.json",
                        expected = UserDto(id = 1, name = "Аня", nickname = null),
                    )
                }
            }
            then {
                run.tests.single().result.isSuccess shouldBe true
            }
        }
    }
})
