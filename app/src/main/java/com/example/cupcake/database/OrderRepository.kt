package com.example.cupcake.database

import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun getAllOrderStream() : Flow<List<Order>>
    fun getOrderStream(id: Int) : Flow<Order>
    suspend fun insertOrder(order: Order)
    suspend fun deleteOrder(order: Order)
    suspend fun updateOrder(order: Order)
}