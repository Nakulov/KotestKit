package io.github.nakulov.kotestkit.readme

class TaskQueue {

    val size: Int get() = tasks.size

    private val tasks = mutableListOf<String>()

    fun add(task: String) {
        tasks.add(task)
    }
}
