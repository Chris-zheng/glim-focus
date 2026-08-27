package com.chaozheng.glim

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DevRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.data.createGlimDatabase
import com.chaozheng.glim.data.remote.SupabaseAuthRepository
import com.chaozheng.glim.design.GlimTheme
import com.chaozheng.glim.ui.account.AccountScreen
import com.chaozheng.glim.ui.focus.FocusScreen
import com.chaozheng.glim.ui.home.HomeScreen
import com.chaozheng.glim.ui.stats.AchievementScreen
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

private const val KEY_LANG = "app_lang"

/**
 * 界面语言：
 * - 首次打开按系统语言自动选择（values/ = 中文默认，values-en/ = 英文，CMP 按系统 locale 自动命中）
 * - 设置内可手动更换并持久化（下次启动生效）
 * - TODO(Phase2)：CMP 1.11 无公开 LocalLocale API，进程内即时切换需自定义 i18n 层
 */
@Composable
fun App() {
    GlimTheme(darkTheme = isSystemInDarkTheme()) {
        Surface {
            val db = remember { createGlimDatabase() }
            val focusRepository = remember { FocusRepository(db.focusSessionDao()) }
            val catRepository = remember { CatRepository(db.catProfileDao()) }
            val skinRepository = remember { SkinRepository(db.skinOwnershipDao()) }
            val devRepository = remember {
                DevRepository(db.focusSessionDao(), db.catProfileDao(), db.skinOwnershipDao())
            }
            val authRepository = remember { SupabaseAuthRepository() }
            val loggedIn by authRepository.sessionStatus.collectAsState(initial = false)

            var showFocus by remember { mutableStateOf(false) }
            var showAccount by remember { mutableStateOf(false) }
            var showStats by remember { mutableStateOf(false) }

            // 语言设置（持久化；首启跟随系统由 CMP 自动处理）
            var lang by remember { mutableStateOf(prefsGetString(KEY_LANG) ?: "system") }
            val onLangChange: (String) -> Unit = { newLang ->
                lang = newLang
                prefsSetString(KEY_LANG, newLang)
            }

            when {
                showFocus -> FocusScreen(
                    focusRepository = focusRepository,
                    catRepository = catRepository,
                    skinRepository = skinRepository,
                    isLoggedIn = loggedIn,
                    onRequestLogin = {
                        showFocus = false
                        showAccount = true
                    },
                    onFinish = { showFocus = false },
                )

                showStats -> AchievementScreen(
                    focusRepository = focusRepository,
                    skinRepository = skinRepository,
                    onBack = { showStats = false },
                )

                showAccount -> AccountScreen(
                    authRepository = authRepository,
                    devRepository = devRepository,
                    lang = lang,
                    onLangChange = onLangChange,
                    onBack = { showAccount = false },
                )

                else -> HomeScreen(
                    focusRepository = focusRepository,
                    catRepository = catRepository,
                    isLoggedIn = loggedIn,
                    onStartFocus = { showFocus = true },
                    onOpenStats = { showStats = true },
                    onOpenAccount = { showAccount = true },
                )
            }
        }
    }
}
