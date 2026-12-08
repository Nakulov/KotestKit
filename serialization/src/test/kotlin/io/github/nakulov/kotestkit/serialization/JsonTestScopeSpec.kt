package io.github.nakulov.kotestkit.serialization

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.testing.RanTest
import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.test.config.TestConfig
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import kotlinx.serialization.SerializationException
import kotlinx.serialization.serializer

// 17 тестов спеки одного файла JsonTestScope.kt, делить нельзя.
@Suppress("LargeClass")
class JsonTestScopeSpec : BehaviorSpec({
    given(name = "shouldDecodeTest и shouldEncodeTest: один успешный тест с именем по умолчанию на вызов") {
        `when` {
            val run = runBehaviorSpec {
                withJson {
                    shouldDecodeTest(resource = "dto/user/full.json", expected = makeFullUser())
                    shouldEncodeTest(value = makeFullUser(), resource = "dto/user/full.json")
                }
            }

            then {
                run.tests.map { test -> test.name } shouldBe
                    listOf("dto/user/full.json -> UserDto", "UserDto -> dto/user/full.json")
                run.tests.map { test -> test.path.size } shouldBe listOf(1, 1)
                run.tests.map { test -> test.result.isSuccess } shouldBe listOf(true, true)
            }
        }
    }

    given(name = "shouldEncodeTest: порядок ключей и пробелы в образце не важны") {
        `when` {
            val run = runBehaviorSpec {
                withJson { shouldEncodeTest(value = makeFullUser(), resource = "dto/user/reordered.json") }
            }

            then {
                run.tests.single().result.isSuccess shouldBe true
            }
        }
    }

    given(name = "ведущий / в пути ресурса допускается") {
        `when` {
            val run = runBehaviorSpec {
                withJson { shouldDecodeTest(resource = "/dto/user/full.json", expected = makeFullUser()) }
            }

            then {
                run.tests.single().result.isSuccess shouldBe true
            }
        }
    }

    given(name = "DefaultTestJson: новое поле, новое значение enum и отсутствующее nullable-поле читаются") {
        `when` {
            val run = runBehaviorSpec {
                withJson {
                    shouldDecodeTest(
                        resource = "dto/user/new_server_fields.json",
                        expected = UserDto(id = 1, name = "Аня", nickname = null, role = Role.USER),
                    )
                }
            }

            then {
                run.tests.single().result.isSuccess shouldBe true
            }
        }
    }

    given(name = "shouldDecodeTest: несовпадение поля падает с именем поля, первым в стеке место вызова") {
        var line = 0

        `when` {
            val run = runBehaviorSpec {
                withJson {
                    line = nextLine()
                    shouldDecodeTest(resource = "dto/user/full.json", expected = makeFullUser().copy(name = "Оля"))
                }
            }

            then {
                val test = run.tests.single()
                test.errorMessage() shouldContain "name: expected:<Оля> but was:<Аня>"
                test.firstFrame() shouldBe "JsonTestScopeSpec.kt:$line"
            }
        }
    }

    given(name = "shouldEncodeTest: несовпадение поля падает с путём поля, первым в стеке место вызова") {
        var line = 0

        `when` {
            val run = runBehaviorSpec {
                withJson {
                    line = nextLine()
                    shouldEncodeTest(
                        value = makeFullUser().copy(profile = Profile(city = "Казань")),
                        resource = "dto/user/full.json",
                    )
                }
            }

            then {
                val test = run.tests.single()
                test.errorMessage() shouldContain "At 'profile.city' expected 'Москва' but was 'Казань'"
                test.firstFrame() shouldBe "JsonTestScopeSpec.kt:$line"
            }
        }
    }

    given(name = "shouldDecodeTest: неразбираемый JSON падает с исключением kotlinx и путём поля") {
        `when` {
            val run = runBehaviorSpec {
                withJson { shouldDecodeTest(resource = "dto/user/broken.json", expected = makeFullUser()) }
            }

            then {
                val error = run.tests.single().result.errorOrNull
                (error is SerializationException) shouldBe true
                error?.message shouldContain "\$.id"
            }
        }
    }

    given(name = "отсутствующий ресурс: тест падает с путём ресурса") {
        `when` {
            val run = runBehaviorSpec {
                withJson {
                    shouldDecodeTest(resource = "dto/missing.json", expected = makeFullUser())
                    shouldEncodeTest(value = makeFullUser(), resource = "dto/missing.json")
                }
            }

            then {
                run.tests.map { test -> test.errorMessage() } shouldBe
                    List(size = 2) { "resource dto/missing.json not found" }
            }
        }
    }

    given(name = "options: имя и настройки доходят до Kotest") {
        `when` {
            val run = runBehaviorSpec {
                withJson {
                    shouldDecodeTest(
                        resource = "dto/user/full.json",
                        expected = makeFullUser(),
                        options = TestOptions(name = "decode", config = TestConfig(enabled = false)),
                    )
                    shouldEncodeTest(
                        value = makeFullUser(),
                        resource = "dto/user/full.json",
                        options = TestOptions(name = "encode", config = TestConfig(enabled = false)),
                    )
                }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf("decode", "encode")
                run.tests.map { test -> test.config?.enabled } shouldBe listOf(false, false)
            }
        }
    }

    given(name = "тип без сериализатора: тест падает, спека регистрируется") {
        `when` {
            val run = runBehaviorSpec {
                withJson { shouldDecodeTest(resource = "dto/user/full.json", expected = Any()) }
            }

            then {
                run.specError shouldBe null
                run.tests.single().errorMessage() shouldStartWith "Serializer for class 'Any' is not found"
            }
        }
    }

    given(name = "shouldRoundTripTest: значения по умолчанию, явный null, целое для Float — каждый образец проходит") {
        `when` {
            val run = runBehaviorSpec {
                withJson {
                    shouldRoundTripTest<UserDto>(resource = "samples/user/defaults_omitted.json")
                    shouldRoundTripTest<UserDto>(resource = "samples/user/defaults_explicit.json")
                    shouldRoundTripTest<UserDto>(resource = "samples/user/explicit_null.json")
                    shouldRoundTripTest<SizeDto>(resource = "samples/size.json")
                }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf(
                    "samples/user/defaults_omitted.json <-> UserDto",
                    "samples/user/defaults_explicit.json <-> UserDto",
                    "samples/user/explicit_null.json <-> UserDto",
                    "samples/size.json <-> SizeDto",
                )
                run.tests.map { test -> test.path.size } shouldBe List(size = 4) { 1 }
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 4) { true }
            }
        }
    }

    given(name = "shouldRoundTripTest: полиморфный корень через serializersModule и явный сериализатор") {
        `when` {
            val run = runBehaviorSpec {
                withJson(makeComponentJson()) {
                    shouldRoundTripTest<Component>(resource = "samples/component/text.json")
                    shouldRoundTripTest(resource = "samples/point.json", serializer = PointAsArray)
                }
            }

            then {
                run.tests.map { test -> test.name } shouldBe
                    listOf("samples/component/text.json <-> Component", "samples/point.json <-> Point")
                run.tests.map { test -> test.result.isSuccess } shouldBe listOf(true, true)
            }
        }
    }

    given(name = "shouldRoundTripTest: потерянное поле падает с путём, первым в стеке место вызова") {
        var line = 0

        `when` {
            val run = runBehaviorSpec {
                withJson {
                    line = nextLine()
                    shouldRoundTripTest<UserDto>(resource = "samples/user/lost_field.json")
                }
            }

            then {
                val test = run.tests.single()
                test.errorMessage() shouldContain "At 'role' expected 'OWNER' but was 'USER'"
                test.firstFrame() shouldBe "JsonTestScopeSpec.kt:$line"
            }
        }
    }

    given(name = "shouldRoundTripTest: другой вариант и разная длина массива падают с путём") {
        `when` {
            val run = runBehaviorSpec {
                withJson(makeComponentJson()) {
                    shouldRoundTripTest<Component>(resource = "samples/component/video.json")
                    shouldRoundTripTest<TagsDto>(resource = "samples/tags.json")
                }
            }

            then {
                run.tests.map { test -> test.errorMessage() }.let { (variant, length) ->
                    variant shouldContain "At 'type' expected 'Video' but was 'Unknown'"
                    length shouldContain "At 'tags' expected array length 3 but was 2"
                }
            }
        }
    }

    given(
        name = "shouldRoundTripTest с сериализатором: ошибка разбора — исключение kotlinx, первым в стеке место вызова",
    ) {
        var line = 0

        `when` {
            val run = runBehaviorSpec {
                withJson {
                    line = nextLine()
                    shouldRoundTripTest(resource = "dto/user/broken.json", serializer = serializer<UserDto>())
                }
            }

            then {
                val error = run.tests.single().result.errorOrNull
                (error is SerializationException) shouldBe true
                error?.message shouldContain "\$.id"
                run.tests.single().firstFrame() shouldBe "JsonTestScopeSpec.kt:$line"
            }
        }
    }

    given(name = "shouldRoundTripTest: нет ресурса — падение с путём, упавший образец не останавливает остальные") {
        `when` {
            val run = runBehaviorSpec {
                withJson {
                    shouldRoundTripTest<UserDto>(resource = "samples/missing.json")
                    shouldRoundTripTest(resource = "samples/missing.json", serializer = serializer<UserDto>())
                    shouldRoundTripTest<UserDto>(resource = "samples/user/defaults_omitted.json")
                }
            }

            then {
                run.tests.map { test -> test.errorMessage() } shouldBe
                    List(size = 2) { "resource samples/missing.json not found" } + null
                run.tests.last().result.isSuccess shouldBe true
            }
        }
    }

    given(name = "shouldRoundTripTest: options доходят до Kotest") {
        `when` {
            val run = runBehaviorSpec {
                withJson {
                    shouldRoundTripTest<UserDto>(
                        resource = "samples/size.json",
                        options = TestOptions(name = "reified", config = TestConfig(enabled = false)),
                    )
                    shouldRoundTripTest(
                        resource = "samples/point.json",
                        serializer = PointAsArray,
                        options = TestOptions(name = "explicit", config = TestConfig(enabled = false)),
                    )
                }
            }

            then {
                run.tests.map { test -> test.name } shouldBe listOf("reified", "explicit")
                run.tests.map { test -> test.config?.enabled } shouldBe listOf(false, false)
            }
        }
    }
})

private fun RanTest.errorMessage(): String? = result.errorOrNull?.message
