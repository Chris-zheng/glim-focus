package com.chaozheng.glim.util

import androidx.compose.runtime.Composable

@Composable
actual fun AppBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS 系统无物理/侧滑返回键拦截需求
}
