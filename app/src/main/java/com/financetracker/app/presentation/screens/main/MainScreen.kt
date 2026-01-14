package com.financetracker.app.presentation.screens.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.financetracker.app.presentation.components.AddTransactionDialog
import com.financetracker.app.presentation.screens.home.HomeScreen
import com.financetracker.app.presentation.screens.budget.BudgetScreen
import com.financetracker.app.presentation.screens.reports.ReportsScreen
import com.financetracker.app.presentation.screens.settings.SettingsScreen
import com.financetracker.app.presentation.viewmodel.SettingsViewModel
import com.financetracker.app.presentation.viewmodel.TransactionViewModel
import com.financetracker.app.util.getCurrencySymbol

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: TransactionViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    var selectedItem by remember { mutableStateOf(0) }
    var showAddTransactionDialog by remember { mutableStateOf(false) }
    val currency by settingsViewModel.currency.collectAsState()
    val currencySymbol = getCurrencySymbol(currency)
    
    val items = listOf(
        BottomNavItem("Home", Icons.Default.Home, "home"),
        BottomNavItem("Reports", Icons.Default.BarChart, "reports"),
        BottomNavItem("Budgets", Icons.Default.AccountBalanceWallet, "budgets"),
        BottomNavItem("Settings", Icons.Default.Settings, "settings")
    )
    
    if (showAddTransactionDialog) {
        AddTransactionDialog(
            onDismiss = { showAddTransactionDialog = false },
            onConfirm = { transaction ->
                viewModel.addTransaction(transaction)
            },
            currencySymbol = currencySymbol
        )
    }
    
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                item.icon, 
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp)
                            ) 
                        },
                        label = { 
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelMedium
                            ) 
                        },
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            navController.navigate(item.route) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedItem == 0) {
                FloatingActionButton(
                    onClick = { showAddTransactionDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(
                        Icons.Default.Add, 
                        contentDescription = "Add Transaction",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen()
            }
            composable("reports") {
                ReportsScreen()
            }
            composable("budgets") {
                BudgetScreen()
            }
            composable("settings") {
                SettingsScreen()
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String
)
