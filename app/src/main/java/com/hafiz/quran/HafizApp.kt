package com.hafiz.quran

import android.app.Application
import com.hafiz.quran.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class HafizApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@HafizApp)
            modules(appModule)
        }
    }
}
