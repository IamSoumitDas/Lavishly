package com.soumit.lavishly

import android.app.Application
import com.soumit.lavishly.data.LavishlyAppContainer

class LavishlyApplication : Application() {
    lateinit var appContainer: LavishlyAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = LavishlyAppContainer(this)
    }
}
