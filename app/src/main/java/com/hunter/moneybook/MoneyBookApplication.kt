package com.hunter.moneybook

import android.app.Application
import com.hunter.moneybook.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MoneyBookApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MoneyBookApplication)
            modules(appModule)
        }
    }
}
