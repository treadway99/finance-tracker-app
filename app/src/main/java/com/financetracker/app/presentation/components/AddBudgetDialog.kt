package com.financetracker.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.financetracker.app.domain.model.Budget
import com.financetracker.app.domain.model.BudgetPeriod
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBudgetDialog(
    onDismiss: () -> Unit,
    onConfirm: (Budget) -> Unit,
    userId: String,
    currencySymbol: String = "$"
) {
    var category by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedPeriod by remember { mutableStateOf(BudgetPeriod.MONTHLY) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showPeriodDropdown by remember { mutableStateOf(false) }
    
    val categories = listOf(
        "Housing", "Food & Dining", "Shopping", "Transportation", "Bills & Utilities",
        "Entertainment", "Healthcare", "Education", "Other"
    )
    
    val periods = listOf(
        BudgetPeriod.WEEKLY to "Weekly",
        BudgetPeriod.MONTHLY to "Monthly",
        BudgetPeriod.YEARLY to "Yearly"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Budget") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category
                ExposedDropdownMenuBox(
                    expanded = showCategoryDropdown,
                    onExpandedChange = { showCategoryDropdown = it }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, "")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = showCategoryDropdown,
                        onDismissRequest = { showCategoryDropdown = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    showCategoryDropdown = false
                                }
                            )
                        }
                    }
                }
                
                // Amount
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Budget Amount") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    prefix = { Text(currencySymbol) },
                    singleLine = true
                )
                
                // Period
                ExposedDropdownMenuBox(
                    expanded = showPeriodDropdown,
                    onExpandedChange = { showPeriodDropdown = it }
                ) {
                    OutlinedTextField(
                        value = periods.find { it.first == selectedPeriod }?.second ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Period") },
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, "")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = showPeriodDropdown,
                        onDismissRequest = { showPeriodDropdown = false }
                    ) {
                        periods.forEach { (period, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedPeriod = period
                                    showPeriodDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amountValue = amount.toDoubleOrNull()
                    if (category.isNotBlank() && amountValue != null && amountValue > 0) {
                        val calendar = Calendar.getInstance()
                        val startDate = calendar.time
                        
                        // Calculate end date based on period
                        when (selectedPeriod) {
                            BudgetPeriod.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                            BudgetPeriod.MONTHLY -> calendar.add(Calendar.MONTH, 1)
                            BudgetPeriod.YEARLY -> calendar.add(Calendar.YEAR, 1)
                        }
                        val endDate = calendar.time
                        
                        val budget = Budget(
                            id = UUID.randomUUID().toString(),
                            categoryId = category,
                            amount = amountValue,
                            period = selectedPeriod,
                            startDate = startDate,
                            endDate = endDate,
                            alertThreshold = 0.8,
                            spent = 0.0
                        )
                        onConfirm(budget)
                        onDismiss()
                    }
                },
                enabled = category.isNotBlank() && 
                         amount.toDoubleOrNull() != null && 
                         amount.toDoubleOrNull()!! > 0
            ) {
                Text("Set Budget")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
