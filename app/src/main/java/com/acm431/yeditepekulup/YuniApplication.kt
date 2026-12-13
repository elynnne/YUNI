package com.acm431.yeditepekulup

import android.app.Application
import com.acm431.yeditepekulup.di.AppContainer

class YuniApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
