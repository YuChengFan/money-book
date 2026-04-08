package com.hunter.moneybook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hunter.moneybook.ui.navigation.AppNavigation
import com.hunter.moneybook.ui.theme.MoneyBookTheme
import com.hunter.moneybook.viewmodel.ExpenseViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ExpenseViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoneyBookTheme {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
