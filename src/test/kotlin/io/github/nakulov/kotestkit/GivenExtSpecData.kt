package io.github.nakulov.kotestkit

fun makeSeenArgs(): List<List<String>> {
    return makeSeenArgsOneToThree() + makeSeenArgsFourToFive() + makeSeenArgsSixToEight()
}

fun makeSeenArgsOneToThree(): List<List<String>> {
    return listOf(
        listOf(element = "1"),
        listOf(
            "1",
            "2",
        ),
        listOf(
            "1",
            "2",
            "3",
        ),
    )
}

fun makeSeenArgsFourToFive(): List<List<String>> {
    return listOf(
        listOf(
            "1",
            "2",
            "3",
            "4",
        ),
        listOf(
            "1",
            "2",
            "3",
            "4",
            "5",
        ),
    )
}

fun makeSeenArgsSixToEight(): List<List<String>> {
    return listOf(
        listOf(
            "1",
            "2",
            "3",
            "4",
            "5",
            "6",
        ),
        listOf(
            "1",
            "2",
            "3",
            "4",
            "5",
            "6",
            "7",
        ),
        listOf(
            "1",
            "2",
            "3",
            "4",
            "5",
            "6",
            "7",
            "8",
        ),
    )
}

fun makeCaseNames(): List<String> {
    return listOf(
        "Case1(arg1=1)",
        "Case1(arg1=p)",
        "Case2(arg1=1, arg2=2)",
        "Case2(arg1=p, arg2=q)",
        "Case3(arg1=1, arg2=2, arg3=3)",
        "Case3(arg1=p, arg2=q, arg3=r)",
        "Case4(arg1=1, arg2=2, arg3=3, arg4=4)",
        "Case4(arg1=p, arg2=q, arg3=r, arg4=s)",
        "Case5(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5)",
        "Case5(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t)",
        "Case6(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5, arg6=6)",
        "Case6(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t, arg6=u)",
        "Case7(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5, arg6=6, arg7=7)",
        "Case7(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t, arg6=u, arg7=v)",
        "Case8(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5, arg6=6, arg7=7, arg8=8)",
        "Case8(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t, arg6=u, arg7=v, arg8=w)",
    )
}
