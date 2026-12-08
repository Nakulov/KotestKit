package io.github.nakulov.kotestkit.readme

class OrderService(
    private val repository: OrderRepository,
) {

    suspend fun place(order: Order) {
        repository.save(order)
    }
}
