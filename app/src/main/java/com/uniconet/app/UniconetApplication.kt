package com.uniconet.app

import android.app.Application
import com.uniconet.app.di.AppContainer

class UniconetApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
