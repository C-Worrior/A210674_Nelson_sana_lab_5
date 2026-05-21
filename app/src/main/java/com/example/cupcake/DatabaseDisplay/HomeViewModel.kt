package com.example.cupcake.DatabaseDisplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cupcake.database.Order
import com.example.cupcake.database.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn


class HomeViewModel( private val orderRepository: OrderRepository ) : ViewModel() {


}
