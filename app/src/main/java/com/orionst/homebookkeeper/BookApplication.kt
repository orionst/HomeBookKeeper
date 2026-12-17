package com.orionst.homebookkeeper

import android.app.Application
import com.orionst.homebookkeeper.di.AppContainer

class BookApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
