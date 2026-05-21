package com.example.cupcake

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cupcake.database.Order
import java.text.NumberFormat

/**
 * Composable that displays a list of orders.
 */

@Composable
fun OrderListScreen(
    orderList: List<Order>,
    onDelete: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        if (orderList.isEmpty()) {
            Text(
                text = "There are no orders in the list",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))
            )
        } else {
            OrderListContent(
                orderList = orderList,
                onDelete = onDelete,
                onAdd = onAdd,
                modifier = Modifier
            )
        }
    }
}

/**
 * Composable that displays the list of orders using a LazyColumn.
 */
@Composable
private fun OrderListContent(
    orderList: List<Order>,
    onDelete: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(id = R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        items(items = orderList, key = { it.id }) { order ->
            OrderItem(
                order = order,
                onDelete = onDelete,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    Button(
        onClick = onAdd,
        modifier = Modifier,
    ) {
        Text(text = "Add Order")
    }
}

/**
 * Composable that displays a single order item.
 */
@Composable
private fun OrderItem(
    order: Order,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.flavor,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(
                        R.string.total_price,
                        NumberFormat.getCurrencyInstance().format(order.price)
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = onDelete ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete order"
                    )
                }
            }
            Text(
                text = pluralStringResource(R.plurals.cupcakes, order.quantity, order.quantity),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.pickup_date) + ": " + order.date,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
