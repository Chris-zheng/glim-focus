package com.chaozheng.glim.util

import android.content.Context
import com.chaozheng.glim.data.appContext
import java.util.Locale

private val prefs by lazy {
    appContext.getSharedPreferences("glim_prefs", Context.MODE_PRIVATE)
}

actual fun prefsGetString(key: String): String? = prefs.getString(key, null)

actual fun prefsSetString(key: String, value: String) {
    prefs.edit().putString(key, value).apply()
}

actual fun currentSystemLanguage(): String = Locale.getDefault().language
