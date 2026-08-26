package com.chaozheng.glim

import android.app.Application
import com.chaozheng.glim.data.appContext

class GlimApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
    }
}
