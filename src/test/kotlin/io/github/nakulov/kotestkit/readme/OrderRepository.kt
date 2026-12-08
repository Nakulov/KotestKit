package io.github.nakulov.kotestkit.readme

interface OrderRepository {

    suspend fun save(order: Order)
}
