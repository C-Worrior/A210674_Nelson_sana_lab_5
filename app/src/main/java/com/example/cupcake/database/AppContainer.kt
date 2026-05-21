package com.example.cupcake.database

import android.content.Context

interface AppContainer {
    val orderRepository: OrderRepository
}

/**
 * [AppContainer] implementation that provides instance of [OfflineItemsRepository]
 */
class AppDataContainer(private val context: Context) : AppContainer {

    override val orderRepository: OrderRepository by lazy {
        OfflineOrderRepository(OrderDatabase.getDatabase(context).orderDao())
    }
}