package io.github.nakulov.kotestkit.readme

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class GreeterSpec : BehaviorSpec({
    val greeter = Greeter()

    shouldReturnTest(expected = "Привет, Аня!") { greeter.greet(name = "Аня") }
})
