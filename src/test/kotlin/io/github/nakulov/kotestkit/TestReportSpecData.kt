package io.github.nakulov.kotestkit

fun makeSame(value: Int): Int {
    return value
}

fun makeShownValueNames(): List<String> {
    return listOf(
        "\"abc\" -> 0",
        "3 -> 0",
        "RED -> 0",
        "User(id=1) -> 0",
        "[1, 2] -> 0",
        "Repo -> 0",
        "Holder(repo=Repo) -> 0",
        "[Repo] -> 0",
        "<anonymous> -> 0",
        "<lambda> -> 0",
        "<empty string> -> 0",
        "<null> -> 0",
        "() -> kotlin.Int -> 0",
        "fun makeSame(kotlin.Int): kotlin.Int -> 0",
        "\"user@abc\" -> 0",
        "\"com.acme.Foo@abc\" -> 0",
    )
}

fun makeTruncatedValueNames(): List<String> {
    return listOf(
        "\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\" -> 0",
        "\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa… -> 0",
        "expected \"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb…",
    )
}

fun makeThrowingValueNames(): List<String> {
    return listOf(
        "ThrowingToString -> 0",
        "CyclicToString -> 0",
        "<anonymous> -> 0",
        "\"следующий\" -> 0",
    )
}

fun makeFourSuccesses(): List<Boolean> {
    return listOf(true, true, true, true)
}
