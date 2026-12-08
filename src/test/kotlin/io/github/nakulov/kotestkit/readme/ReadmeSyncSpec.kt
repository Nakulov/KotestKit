package io.github.nakulov.kotestkit.readme

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import java.io.File

class ReadmeSyncSpec : BehaviorSpec({
    given(name = "каждый пример из README есть в спеке") {
        `when` {
            val examples = File(/* pathname = */ "src/test/kotlin/io/github/nakulov/kotestkit/readme").walk()
                .filter { file -> file.extension == "kt" && file.name != "ReadmeSyncSpec.kt" }
                .joinToString(separator = "\n") { file -> normalize(file.readText()) }
            val blocks = Regex(pattern = "```kotlin\\n(.*?)```", option = RegexOption.DOT_MATCHES_ALL)
                .findAll(File(/* pathname = */ "README.md").readText())
                .map { match -> match.groupValues[1] }
                .toList()
            then {
                blocks.shouldNotBeEmpty()
                blocks.filterNot { block -> normalize(block) in examples }
                    .shouldBeEmpty()
            }
        }
    }
})

// Исключение KT-TEST-6: текст README и файлов приводится к сравнимому виду — без отступов и крайних пустых строк.
private fun normalize(text: String): String =
    "\n" + text.trim().lines().joinToString(separator = "\n") { line -> line.trim() } + "\n"
