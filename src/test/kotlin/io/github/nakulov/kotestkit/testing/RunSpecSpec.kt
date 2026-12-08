package io.github.nakulov.kotestkit.testing

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.test.TestType
import io.kotest.engine.test.TestResult
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class RunSpecSpec : BehaviorSpec({
    given(name = "спека без тестов даёт пустой отчёт без ошибки") {
        `when` {
            val run = runStringSpec { }
            then {
                run.tests.shouldBeEmpty()
                run.specError.shouldBeNull()
            }
        }
    }

    given(name = "успешный тест попадает в отчёт с именем") {
        `when` {
            val run = runStringSpec { "t" { } }
            then {
                val test = run.tests.single()
                test.name shouldBe "t"
                test.path shouldBe listOf(element = "t")
                test.result.isSuccess shouldBe true
            }
        }
    }

    given(name = "упавший тест виден в отчёте и не роняет внешний") {
        `when` {
            val run = runStringSpec {
                "t" { throw AssertionError(/* detailMessage = */ "boom") }
            }
            then {
                val result = run.tests.single().result
                result.isFailure shouldBe true
                result.errorOrNull?.message shouldBe "boom"
            }
        }
    }

    given(name = "отключённый тест приходит как Ignored с настройками") {
        `when` {
            val run = runStringSpec {
                "t".config(enabled = false) { }
            }
            then {
                val test = run.tests.single()
                test.result.shouldBeInstanceOf<TestResult.Ignored>()
                test.config?.enabled shouldBe false
            }
        }
    }

    given(name = "дерево Given/When/Then: полные пути, родители остаются Success при упавшем Then") {
        `when` {
            val run = runBehaviorSpec {
                given(name = "g") {
                    `when`(name = "w") {
                        then(name = "t") { throw AssertionError(/* detailMessage = */ "boom") }
                    }
                }
            }
            then {
                run.tests.map { test -> test.path } shouldBe listOf(
                    listOf("g", "w", "t"),
                    listOf("g", "w"),
                    listOf(element = "g"),
                )
                run.tests.map { test -> test.result.isSuccess } shouldBe listOf(false, true, true)
            }
        }
    }

    given(name = "префикс и тип узла: у Given и Then свои, у теста StringSpec префикса нет") {
        `when` {
            val behavior = runBehaviorSpec {
                given(name = "g") {
                    `when`(name = "w") {
                        then(name = "t") { }
                    }
                }
            }
            val string = runStringSpec { "t" { } }
            then {
                behavior.tests.map { test -> test.prefix } shouldBe listOf("Then: ", "When: ", "Given: ")
                behavior.tests.map { test -> test.type } shouldBe listOf(
                    TestType.Test,
                    TestType.Container,
                    TestType.Container,
                )
                string.tests.single().prefix.shouldBeNull()
                string.tests.single().type shouldBe TestType.Test
            }
        }
    }

    given(name = "отключённый тест: префикс и тип тоже в отчёте") {
        `when` {
            val run = runBehaviorSpec {
                xgiven(name = "g") { }
            }
            then {
                val test = run.tests.single()
                test.prefix shouldBe "Given: "
                test.type shouldBe TestType.Container
            }
        }
    }

    given(name = "исключение в теле спеки: тестов нет, ошибка в specError") {
        `when` {
            val run = runStringSpec { error(message = "boom") }
            then {
                run.tests.shouldBeEmpty()
                run.specError?.message shouldBe "boom"
            }
        }
    }
})
