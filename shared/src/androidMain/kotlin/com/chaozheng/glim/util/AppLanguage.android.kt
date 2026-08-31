package com.chaozheng.glim.util

import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.chaozheng.glim.data.appContext

/**
 * Android 语言覆盖：Per-app language。
 *
 * 两条路径：
 *   - API 33+：系统级 LocaleManager，设置后立即生效并被系统记住
 *     （用户也能在「设置 → 应用 → Glim Focus → 语言」里看到并修改）
 *   - API 24~32：AppCompat 的向后兼容实现，写入应用私有存储并在
 *     Activity 重建时应用
 *
 * 与 iOS 不同，Android 侧**通常无需手动重启**：两条路径都会触发
 * Activity 重建，Compose 随新 Configuration 重组。
 *
 * ⚠️ 本实现未在真机/模拟器上验证过（本机为 macOS，Android 侧由另一台机器负责）。
 * 合并前需在 Android 上确认：切换后界面立即变化、重启后保持、
 * 且"跟随系统"能正确回退。
 */
actual fun applyAppLanguage(tag: String): Boolean {
    val bcp47 = bcp47Of(tag)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val manager = appContext.getSystemService(LocaleManager::class.java)
        manager?.applicationLocales =
            if (bcp47 == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(bcp47)
        false // 立即生效
    } else {
        AppCompatDelegate.setApplicationLocales(
            if (bcp47 == null) LocaleListCompat.getEmptyLocaleList()
            else LocaleListCompat.forLanguageTags(bcp47)
        )
        false // AppCompat 会重建 Activity
    }
}
