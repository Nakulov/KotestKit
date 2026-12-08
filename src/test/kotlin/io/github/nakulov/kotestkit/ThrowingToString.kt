package io.github.nakulov.kotestkit

internal class ThrowingToString {

    override fun toString(): String = error(message = "x")
}
