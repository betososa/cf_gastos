package com.betososah.gastos

import android.app.Application
import com.betososah.gastos.di.AppContainer

class GastosApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
