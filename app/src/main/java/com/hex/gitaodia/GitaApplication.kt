package com.hex.gitaodia

import android.app.Application
import com.hex.gitaodia.di.AppContainer

class GitaApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
