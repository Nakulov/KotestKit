package io.github.nakulov.kotestkit

import io.github.nakulov.kotestkit.testing.runBehaviorSpec
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

// Тесты 1–8 входов и заглушек: спека одного файла GivenExt.kt, делить нельзя.
@Suppress("LargeClass")
class GivenExtSpec : BehaviorSpec({
    given(name = "1–8 входов: все аргументы доходят до блока в своём порядке") {
        val seen = mutableListOf<List<String>>()
        `when` {
            runBehaviorSpec {
                withGivens(nameFn = { case -> "$case" }, case(arg1 = "1")) { a ->
                    seen += listOf(a)
                }
                withGivens(nameFn = { case -> "$case" }, case(arg1 = "1", arg2 = "2")) { a, b ->
                    seen += listOf(a, b)
                }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                    ),
                ) { a, b, c ->
                    seen += listOf(
                        a,
                        b,
                        c,
                    )
                }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                    ),
                ) { a, b, c, d ->
                    seen += listOf(
                        a,
                        b,
                        c,
                        d,
                    )
                }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                    ),
                ) { a, b, c, d, e ->
                    seen += listOf(
                        a,
                        b,
                        c,
                        d,
                        e,
                    )
                }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                        arg6 = "6",
                    ),
                ) { a, b, c, d, e, f ->
                    seen += listOf(
                        a,
                        b,
                        c,
                        d,
                        e,
                        f,
                    )
                }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                        arg6 = "6",
                        arg7 = "7",
                    ),
                ) { a, b, c, d, e, f, g ->
                    seen += listOf(
                        a,
                        b,
                        c,
                        d,
                        e,
                        f,
                        g,
                    )
                }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                        arg6 = "6",
                        arg7 = "7",
                        arg8 = "8",
                    ),
                ) { a, b, c, d, e, f, g, h ->
                    seen += listOf(
                        a,
                        b,
                        c,
                        d,
                        e,
                        f,
                        g,
                        h,
                    )
                }
            }
            then {
                seen shouldBe makeSeenArgs()
            }
        }
    }

    given(name = "1–8 входов: на каждый случай один контейнер с именем из nameFn") {
        `when` {
            val run = runBehaviorSpec {
                withGivens(
                    nameFn = { case -> "$case" },
                    case(arg1 = "1"),
                    case(arg1 = "p"),
                ) { _ -> }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(arg1 = "1", arg2 = "2"),
                    case(arg1 = "p", arg2 = "q"),
                ) { _, _ -> }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                    ),
                    case(
                        arg1 = "p",
                        arg2 = "q",
                        arg3 = "r",
                    ),
                ) { _, _, _ -> }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                    ),
                    case(
                        arg1 = "p",
                        arg2 = "q",
                        arg3 = "r",
                        arg4 = "s",
                    ),
                ) { _, _, _, _ -> }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                    ),
                    case(
                        arg1 = "p",
                        arg2 = "q",
                        arg3 = "r",
                        arg4 = "s",
                        arg5 = "t",
                    ),
                ) { _, _, _, _, _ -> }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                        arg6 = "6",
                    ),
                    case(
                        arg1 = "p",
                        arg2 = "q",
                        arg3 = "r",
                        arg4 = "s",
                        arg5 = "t",
                        arg6 = "u",
                    ),
                ) { _, _, _, _, _, _ -> }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                        arg6 = "6",
                        arg7 = "7",
                    ),
                    case(
                        arg1 = "p",
                        arg2 = "q",
                        arg3 = "r",
                        arg4 = "s",
                        arg5 = "t",
                        arg6 = "u",
                        arg7 = "v",
                    ),
                ) { _, _, _, _, _, _, _ -> }
                withGivens(
                    nameFn = { case -> "$case" },
                    case(
                        arg1 = "1",
                        arg2 = "2",
                        arg3 = "3",
                        arg4 = "4",
                        arg5 = "5",
                        arg6 = "6",
                        arg7 = "7",
                        arg8 = "8",
                    ),
                    case(
                        arg1 = "p",
                        arg2 = "q",
                        arg3 = "r",
                        arg4 = "s",
                        arg5 = "t",
                        arg6 = "u",
                        arg7 = "v",
                        arg8 = "w",
                    ),
                ) { _, _, _, _, _, _, _, _ -> }
            }
            then {
                run.tests.map { test -> test.name } shouldBe makeCaseNames()
                run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 16) { true }
            }
        }
    }
})
