package com.hunter.moneybook.di

import com.hunter.moneybook.data.ExpenseDatabase
import com.hunter.moneybook.repository.ExpenseRepository
import com.hunter.moneybook.viewmodel.ExpenseViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { ExpenseDatabase.getDatabase(androidContext()) }
    single { get<ExpenseDatabase>().expenseDao() }
    single { ExpenseRepository(get()) }
    viewModel { ExpenseViewModel(get()) }
}
