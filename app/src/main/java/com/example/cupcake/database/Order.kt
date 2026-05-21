package com.example.cupcake.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Order_Table")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val quantity: Int,
    val flavor: String,
    val date: String,
    val price: Double
)