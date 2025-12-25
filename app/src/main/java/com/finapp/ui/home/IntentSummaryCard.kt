package com.finapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IntentSummaryCard(
    spent: Double,
    limit: Double,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onEdit() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("This Month", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            val left = limit - spent
            Text(
                "₹${"%,d".format(spent.toLong())} spent · ₹${"%,d".format(left.toLong())} left",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
