package com.chaozheng.glim.util

import android.content.pm.ApplicationInfo
import com.chaozheng.glim.data.appContext

actual val isDebugBuild: Boolean
    get() = (appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
