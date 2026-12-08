package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class TestReportSpec : BehaviorSpec({
    given(name = "значения показываются без адресов объектов") {
        val lambda: () -> Int = { 1 }
        val suspendLambda: suspend () -> Int = { 1 }

        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0, input = "abc") { _ -> 0 }
                shouldReturnTest(expected = 0, input = 3) { _ -> 0 }
                shouldReturnTest(expected = 0, input = Color.RED) { _ -> 0 }
                shouldReturnTest(expected = 0, input = User(id = 1)) { _ -> 0 }
                shouldReturnTest(expected = 0, input = listOf(1, 2)) { _ -> 0 }
                shouldReturnTest(expected = 0, input = Repo()) { _ -> 0 }
                shouldReturnTest(expected = 0, input = Holder(repo = Repo())) { _ -> 0 }
                shouldReturnTest(expected = 0, input = listOf(Repo())) { _ -> 0 }
                shouldReturnTest(expected = 0, input = object {}) { _ -> 0 }
                shouldReturnTest(expected = 0, input = lambda) { _ -> 0 }
                shouldReturnTest(expected = 0, input = "") { _ -> 0 }
                shouldReturnTest(expected = 0, input = null) { _ -> 0 }
                shouldReturnTest(expected = 0, input = suspendLambda) { _ -> 0 }
                shouldReturnTest(expected = 0, input = ::makeSame) { _ -> 0 }
                shouldReturnTest(expected = 0, input = "user@abc") { _ -> 0 }
                shouldReturnTest(expected = 0, input = "com.acme.Foo@abc") { _ -> 0 }
            }

            then {
                lambda::class.java.name shouldContain "\$\$Lambda"
                run.getTestNames() shouldBe makeShownValueNames()
            }
        }
    }

    given(name = "значение длиннее 40 символов обрезается, кавычки считаются") {
        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0, input = "a".repeat(n = 38)) { _ -> 0 }
                shouldReturnTest(expected = 0, input = "a".repeat(n = 39)) { _ -> 0 }
                shouldReturnTest(expected = "b".repeat(n = 100)) { "b".repeat(n = 100) }
            }

            then {
                run.getTestNames() shouldBe makeTruncatedValueNames()
            }
        }
    }

    given(name = "вход с бросающим toString: спека не падает, в имени имя класса, следующий тест выполняется") {
        val throwing = object {
            override fun toString(): String = error(message = "x")
        }

        `when` {
            val run = runStringSpec {
                shouldReturnTest(expected = 0, input = ThrowingToString()) { _ -> 0 }
                shouldReturnTest(expected = 0, input = CyclicToString()) { _ -> 0 }
                shouldReturnTest(expected = 0, input = throwing) { _ -> 0 }
                shouldReturnTest(expected = 0, input = "следующий") { _ -> 0 }
            }

            then {
                run.specError shouldBe null
                run.getTestNames() shouldBe makeThrowingValueNames()
                run.getTestSuccesses() shouldBe makeFourSuccesses()
            }
        }
    }
})
