package com.chaozheng.glim

import android.app.Application
import com.chaozheng.glim.di.initKoin

class MuseumApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
