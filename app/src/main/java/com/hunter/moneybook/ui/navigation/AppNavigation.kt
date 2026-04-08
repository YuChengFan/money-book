package com.hunter.moneybook.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hunter.moneybook.ui.screen.AddExpenseScreen
import com.hunter.moneybook.ui.screen.HistoryScreen
import com.hunter.moneybook.ui.screen.HomeScreen
import com.hunter.moneybook.viewmodel.ExpenseViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddExpense : Screen("add_expense")
    object History : Screen("history")
}

@Composable
fun AppNavigation(viewModel: ExpenseViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onAddExpense = { navController.navigate(Screen.AddExpense.route) },
                onViewHistory = { navController.navigate(Screen.History.route) }
            )
        }
        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.History.route) {
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
