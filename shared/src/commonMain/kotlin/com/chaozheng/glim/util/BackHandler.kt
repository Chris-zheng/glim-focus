package com.chaozheng.glim.util

import androidx.compose.runtime.Composable

/**
 * 跨平台系统返回键/手势拦截。
 * Android 端拦截物理返回按键与屏幕侧滑返回手势；
 * iOS 端为空操作（iOS 依赖手势与视图自身交互）。
 */
@Composable
expect fun AppBackHandler(enabled: Boolean = true, onBack: () -> Unit)
