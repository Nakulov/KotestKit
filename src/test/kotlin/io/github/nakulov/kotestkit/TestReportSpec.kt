package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runStringSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class TestReportSpec : BehaviorSpec({
    given(name = "значения показываются без адресов объектов") {
        val lambda: () -> Int = { 1 }
        val suspendLambda: suspend () -> Int = { 1 }
        val cases = listOf<Pair<Any?, String>>(
            "abc" to "\"abc\"",
            3 to "3",
            Color.RED to "RED",
            User(id = 1) to "User(id=1)",
            listOf(1, 2) to "[1, 2]",
            Repo() to "Repo",
            Holder(repo = Repo()) to "Holder(repo=Repo)",
            listOf(Repo()) to "[Repo]",
            object {} to "<anonymous>",
            lambda to "<lambda>",
            "" to "<empty string>",
            null to "<null>",
            suspendLambda to "() -> kotlin.Int",
            ::same to "fun same(kotlin.Int): kotlin.Int",
            "user@abc" to "\"user@abc\"",
            "com.acme.Foo@abc" to "\"com.acme.Foo@abc\"",
        )

        `when` {
            val run = runStringSpec {
                cases.forEach { (value, _) -> shouldReturnTest(expected = 0, input = value) { _ -> 0 } }
            }

            then {
                lambda::class.java.name shouldContain "\$\$Lambda"
                run.tests.map { test -> test.name } shouldBe cases.map { (_, shown) -> "$shown -> 0" }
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
                run.tests.map { test -> test.name } shouldBe listOf(
                    "\"${"a".repeat(n = 38)}\" -> 0",
                    "\"${"a".repeat(n = 39)}… -> 0",
                    "expected \"${"b".repeat(n = 39)}…",
                )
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
                run.tests.map { test -> test.name } shouldBe listOf(
                    "ThrowingToString -> 0",
                    "CyclicToString -> 0",
                    "<anonymous> -> 0",
                    "\"следующий\" -> 0",
                )
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 4) { true }
            }
        }
    }
})

private fun same(value: Int): Int = value
