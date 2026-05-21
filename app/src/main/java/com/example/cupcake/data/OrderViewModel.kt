/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.cupcake.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cupcake.CupcakeApplication
import com.example.cupcake.database.Order
import com.example.cupcake.database.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Price for a single cupcake */
private const val PRICE_PER_CUPCAKE = 2.00

/** Additional cost for same day pickup of an order */
private const val PRICE_FOR_SAME_DAY_PICKUP = 3.00

/**
 * [OrderViewModel] holds information about a cupcake order in terms of quantity, flavor, and
 * pickup date. It also knows how to calculate the total price based on these order details.
 */
class OrderViewModel(private val orderRepository: OrderRepository) : ViewModel() {

    /**
     * Cupcake state for this order
     */
    private val _uiState = MutableStateFlow(OrderUiState(OrderDetails()))
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    fun updateUiState(orderDetails: OrderDetails) {
        _uiState.update { currentState ->
            currentState.copy(
                orderDetails = orderDetails,
                isEntryValid = validateInput(orderDetails)
            )
        }
    }

    fun setQuantity(numberCupcakes: Int) {
        updateUiState(
            _uiState.value.orderDetails.copy(
                quantity = numberCupcakes,
                price = calculatePrice(quantity = numberCupcakes)
            )
        )
    }

    /**
     * Set the [desiredFlavor] of cupcakes for this order's state.
     * Only 1 flavor can be selected for the whole order.
     */
    fun setFlavor(desiredFlavor: String) {
        updateUiState(
            _uiState.value.orderDetails.copy(
                flavor = desiredFlavor
            )
        )
    }

    /**
     * Set the [pickupDate] for this order's state and update the price
     */
    fun setDate(pickupDate: String) {
        updateUiState(
            _uiState.value.orderDetails.copy(
                date = pickupDate,
                pickupDate = pickupDate,
                price = calculatePrice(pickupDate = pickupDate)
            )
        )
    }

    /**
     * Reset the order state
     */
    fun resetOrder() {
        _uiState.value = OrderUiState(OrderDetails())
    }

    /**
     * Saves the order to the database
     */
    suspend fun saveOrder() {
        if (validateInput(_uiState.value.orderDetails)) {
            orderRepository.insertOrder(_uiState.value.orderDetails.toOrder())
        }
    }

    suspend fun deleteOrder(order: Order) {
        orderRepository.deleteOrder(order)
    }

    /**
     * Returns the calculated price based on the order details.
     */
    private fun calculatePrice(
        quantity: Int = _uiState.value.orderDetails.quantity,
        pickupDate: String = _uiState.value.orderDetails.pickupDate
    ): String {
        var calculatedPrice = quantity * PRICE_PER_CUPCAKE
        // If the user selected the first option (today) for pickup, add the surcharge
        val options = pickupOptions()
        if (options.isNotEmpty() && options[0] == pickupDate) {
            calculatedPrice += PRICE_FOR_SAME_DAY_PICKUP
        }
        return NumberFormat.getCurrencyInstance().format(calculatedPrice)
    }

    /**
     * Returns a list of date options starting with the current date and the following 3 dates.
     */
    fun pickupOptions(): List<String> {
        val dateOptions = mutableListOf<String>()
        val formatter = SimpleDateFormat("E MMM d", Locale.getDefault())
        val calendar = Calendar.getInstance()
        // add current date and the following 3 dates.
        repeat(4) {
            dateOptions.add(formatter.format(calendar.time))
            calendar.add(Calendar.DATE, 1)
        }
        return dateOptions
    }

    private fun validateInput(orderDetails: OrderDetails): Boolean {
        return orderDetails.quantity > 0
                && orderDetails.flavor.isNotEmpty()
                && orderDetails.date.isNotEmpty()
                && orderDetails.pickupDate.isNotEmpty()
    }

    val homeUiState : StateFlow<HomeUiState> = orderRepository.getAllOrderStream()
        .map { HomeUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = HomeUiState()
        )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

}

data class HomeUiState(val orderList: List<Order> = listOf())

/**
 * Represents Ui State for an Item.
 */
data class OrderUiState(
    val orderDetails: OrderDetails = OrderDetails(),
    val isEntryValid: Boolean = false
)

data class OrderDetails(
    val id: Int = 0,
    val quantity: Int = 0,
    val flavor: String = "",
    val date: String = "",
    val price: String = "",
    val pickupDate: String = ""
)

fun OrderDetails.toOrder(): Order = Order(
    id = id,
    quantity = quantity,
    flavor = flavor,
    date = date,
    price = price.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 0.0
)

fun Order.toOrderDetails(): OrderDetails = OrderDetails(
    id = id,
    quantity = quantity,
    flavor = flavor,
    date = date,
    price = NumberFormat.getCurrencyInstance().format(price),
    pickupDate = date
)

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            OrderViewModel(cupcakeApplication().container.orderRepository)
        }
    }
}

/**
 * Extension function to queries for [Application] object and returns an instance of
 * [CupcakeApplication].
 */
fun CreationExtras.cupcakeApplication(): CupcakeApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CupcakeApplication)
