package com.finapp.ui.intent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.finapp.data.MonthlyIntent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntentSetupScreen(
    onSave: (MonthlyIntent) -> Unit,
    onCancel: () -> Unit = {}
) {
    var total by remember { mutableStateOf("") }
    var food by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("") }
    var bills by remember { mutableStateOf("") }
    var shopping by remember { mutableStateOf("") }

    val currentMonth = remember {
        SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Set Financial Intent") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Your intent for $currentMonth",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "Set a soft limit for your spending. This isn't a strict budget — just a target to keep you aware.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = total,
                onValueChange = { total = it },
                label = { Text("Total Monthly Limit (Required)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text("Optional Category Targets", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = food,
                onValueChange = { food = it },
                label = { Text("Food") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = transport,
                onValueChange = { transport = it },
                label = { Text("Transport") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = bills,
                onValueChange = { bills = it },
                label = { Text("Bills") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = shopping,
                onValueChange = { shopping = it },
                label = { Text("Shopping") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val currentMonthYear = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
                    onSave(
                        MonthlyIntent(
                            monthYear = currentMonthYear,
                            totalLimit = total.toDoubleOrNull() ?: 0.0,
                            foodLimit = food.toDoubleOrNull(),
                            transportLimit = transport.toDoubleOrNull(),
                            billsLimit = bills.toDoubleOrNull(),
                            shoppingLimit = shopping.toDoubleOrNull()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = total.isNotBlank() && total.toDoubleOrNull() != null
            ) {
                Text("Save Intent")
            }
        }
    }
}
