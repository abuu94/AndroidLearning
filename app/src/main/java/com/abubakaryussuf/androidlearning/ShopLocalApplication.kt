package com.abubakaryussuf.androidlearning

import android.app.Application
import com.abubakaryussuf.androidlearning.di.AppContainer

class ShopLocalApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
