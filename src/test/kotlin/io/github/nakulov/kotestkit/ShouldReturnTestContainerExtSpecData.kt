package io.github.nakulov.kotestkit

fun makeDefaultSnapshots(): List<String> {
    return listOf(
        "expected <empty string> true Test null",
        "\"1\" -> \"1\" true Test null",
        "(\"1\", \"2\") -> \"12\" true Test null",
        "(\"1\", \"2\", \"3\") -> \"123\" true Test null",
        "(\"1\", \"2\", \"3\", \"4\") -> \"1234\" true Test null",
        "(\"1\", \"2\", \"3\", \"4\", \"5\") -> \"12345\" true Test null",
        "(\"1\", \"2\", \"3\", \"4\", \"5\", \"6\") -> \"123456\" true Test null",
        "(\"1\", \"2\", \"3\", \"4\", \"5\", \"6\", \"7\") -> \"1234567\" true Test null",
        "(\"1\", \"2\", \"3\", \"4\", \"5\", \"6\", \"7\", \"8\") -> \"12345678\" true Test null",
    )
}

fun makeNamedOptionNames(): List<String> {
    return listOf(
        "named",
        "(1) named",
        "(2) named",
        "(3) named",
        "(4) named",
        "(5) named",
        "(6) named",
        "(7) named",
        "(8) named",
    )
}

fun makeNineFailures(): List<Boolean> {
    return listOf(true, true, true, true, true, true, true, true, true)
}

fun makeSevenSingleSnapshots(): List<String> {
    return listOf(
        "expected 0 true Test null",
        "expected 0 true Test null",
        "expected 0 true Test null",
        "expected 0 true Test null",
        "expected 0 true Test null",
        "expected 0 true Test null",
        "expected 0 true Test null",
    )
}
