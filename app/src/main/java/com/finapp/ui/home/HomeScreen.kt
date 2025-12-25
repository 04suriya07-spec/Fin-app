package com.finapp.ui.home

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finapp.data.Transaction
import java.util.Date

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val transactions by viewModel.transactions.collectAsState()
    val selectedTx by viewModel.selectedTransaction.collectAsState()
    val monthlyIntent by viewModel.monthlyIntent.collectAsState()
    val spentThisMonth by viewModel.spentThisMonth.collectAsState()
    val feedback by viewModel.feedback.collectAsState(initial = null)
    
    // State to toggle intent setup visibility manually (Edit)
    var showIntentSetup by remember { mutableStateOf(false) }

    if (monthlyIntent == null && !showIntentSetup) {
        // First load, if no intent, show setup immediately? 
        // Or wait for user action? The plan says "On app start... if false -> navigate to intent setup"
        // Since we are in Home screen via Navigation, we can just show the setup content.
        // But better is to just render setup screen here.
        com.finapp.ui.intent.IntentSetupScreen(
            onSave = { 
                viewModel.saveIntent(it) 
            }
        )
    } else if (showIntentSetup) {
        com.finapp.ui.intent.IntentSetupScreen(
            onSave = { 
                viewModel.saveIntent(it)
                showIntentSetup = false
            },
            onCancel = { showIntentSetup = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // 1. Intent Summary
            monthlyIntent?.let { intent ->
                IntentSummaryCard(
                    spent = spentThisMonth,
                    limit = intent.totalLimit,
                    onEdit = { showIntentSetup = true }
                )
            }
            
            // 2. Feedback Banner
            feedback?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp)
                )
            }

            // 3. Transactions List
            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions yet.",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp)
                )
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    items(transactions) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            onClick = { viewModel.onTransactionSelected(transaction) }
                        )
                    }
                }
            }
        }
    }

    if (selectedTx != null) {
        CategoryBottomSheet(
            transaction = selectedTx!!,
            onCategorySelected = { category ->
                viewModel.updateCategory(selectedTx!!, category)
            },
            onDismiss = { viewModel.dismissSheet() }
        )
    }
}

@Composable
fun TransactionRow(
    transaction: Transaction,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = transaction.merchant ?: "Unknown",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = DateFormat.format("MMM dd, h:mm a", Date(transaction.timestamp)).toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Column(horizontalAlignment = Alignment.End) {
             Text(
                text = "₹${"%,d".format(transaction.amount.toLong())}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = transaction.category.lowercase().replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
