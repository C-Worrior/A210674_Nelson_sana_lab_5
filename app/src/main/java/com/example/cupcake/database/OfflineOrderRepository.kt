package com.example.cupcake.database

import kotlinx.coroutines.flow.Flow

class OfflineOrderRepository(private val orderDao: OrderDao): OrderRepository {

    override  fun getAllOrderStream(): Flow<List<Order>> = orderDao.getAllItems()
    override  fun getOrderStream(id: Int): Flow<Order> = orderDao.getItem(id)
    override suspend fun insertOrder(order: Order) = orderDao.insert(order)
    override suspend fun updateOrder(order: Order) = orderDao.update(order)
    override suspend fun deleteOrder(order: Order) = orderDao.delete(order)

}