package com.chaozheng.glim.di

/**
 * Koin DI 占位。
 * iOS 入口（iOSApp.swift）调用 KoinKt.doInitKoin()，此函数保持签名兼容；
 * DB/Repository/Timer 等正式注入在 Phase 2 接入。
 */
fun initKoin() {
    // Phase 2: startKoin { modules(appModule) }
}
