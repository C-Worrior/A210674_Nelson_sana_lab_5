package com.example.cupcake.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao{
    @Insert
    suspend fun insert(order: Order)

    @Update
    suspend fun update(order: Order)

    @Delete
    suspend fun delete(order: Order)

    @Query("SELECT * from Order_Table WHERE id = :id")
    fun getItem(id: Int): Flow<Order>

    @Query("SELECT * from Order_Table ORDER BY id ASC")
    fun getAllItems(): Flow<List<Order>>
}