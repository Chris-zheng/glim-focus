package com.chaozheng.glim.ui.account

import com.chaozheng.glim.util.shareText
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.domain.export.DataExport
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.analytics.analyticsSetEnabled
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DevRepository
import com.chaozheng.glim.data.remote.AuthRepository
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.cozy.CozyCard
import com.chaozheng.glim.design.cozy.squishyClick
import com.chaozheng.glim.design.paperDrop
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.domain.pro.ProService
import com.chaozheng.glim.domain.pro.developerHint
import com.chaozheng.glim.shared.generated.resources.export_title
import com.chaozheng.glim.shared.generated.resources.export_json
import com.chaozheng.glim.shared.generated.resources.export_desc
import com.chaozheng.glim.shared.generated.resources.export_csv
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.ambience_sub
import com.chaozheng.glim.shared.generated.resources.card_style_title
import com.chaozheng.glim.shared.generated.resources.paywall_entry_from_share
import com.chaozheng.glim.shared.generated.resources.paywall_buy
import com.chaozheng.glim.shared.generated.resources.ambience_title
import com.chaozheng.glim.shared.generated.resources.account_back
import com.chaozheng.glim.shared.generated.resources.account_email_label
import com.chaozheng.glim.shared.generated.resources.account_sign_out
import com.chaozheng.glim.shared.generated.resources.account_sync_line
import com.chaozheng.glim.shared.generated.resources.account_title
import com.chaozheng.glim.shared.generated.resources.dev_reset
import com.chaozheng.glim.shared.generated.resources.dev_reset_done
import com.chaozheng.glim.shared.generated.resources.login_apple
import com.chaozheng.glim.shared.generated.resources.login_email
import com.chaozheng.glim.shared.generated.resources.login_google
import com.chaozheng.glim.shared.generated.resources.login_or
import com.chaozheng.glim.shared.generated.resources.login_password
import com.chaozheng.glim.shared.generated.resources.login_submit
import com.chaozheng.glim.shared.generated.resources.login_subtitle
import com.chaozheng.glim.shared.generated.resources.login_switch_register
import com.chaozheng.glim.shared.generated.resources.login_switch_signin
import com.chaozheng.glim.shared.generated.resources.pro_locked
import com.chaozheng.glim.shared.generated.resources.pro_owned
import com.chaozheng.glim.shared.generated.resources.register_submit
import com.chaozheng.glim.shared.generated.resources.reminder_desc
import com.chaozheng.glim.shared.generated.resources.reminder_off
import com.chaozheng.glim.shared.generated.resources.reminder_on
import com.chaozheng.glim.shared.generated.resources.reminder_title
import com.chaozheng.glim.shared.generated.resources.analytics_desc
import com.chaozheng.glim.shared.generated.resources.analytics_off
import com.chaozheng.glim.shared.generated.resources.analytics_on
import com.chaozheng.glim.shared.generated.resources.analytics_title
import com.chaozheng.glim.shared.generated.resources.rename_btn
import com.chaozheng.glim.shared.generated.resources.rename_cancel
import com.chaozheng.glim.shared.generated.resources.rename_current
import com.chaozheng.glim.shared.generated.resources.rename_hint
import com.chaozheng.glim.shared.generated.resources.rename_save
import com.chaozheng.glim.shared.generated.resources.rename_title
import com.chaozheng.glim.shared.generated.resources.rename_unnamed
import com.chaozheng.glim.shared.generated.resources.settings_lang_en
import com.chaozheng.glim.shared.generated.resources.settings_lang_system
import com.chaozheng.glim.shared.generated.resources.settings_lang_restart
import com.chaozheng.glim.shared.generated.resources.settings_lang_title
import com.chaozheng.glim.shared.generated.resources.settings_lang_zh
import com.chaozheng.glim.util.isDebugBuild
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.util.requestNotificationPermissionIfNeeded
import com.chaozheng.glim.util.scheduleCompanionReminder
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * 账号页：未登录 → 登录/注册表单；已登录 → 账号信息 + 退出。
 * M1：邮箱登录（Apple/Google 原生登录 Phase 1 后半接入）。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun AccountScreen(
    authRepository: AuthRepository,
    catRepository: CatRepository,
    focusRepository: FocusRepository,
    devRepository: DevRepository,
    lang: String,
    langNeedsRestart: Boolean = false,
    onLangChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    val loggedIn by authRepository.sessionStatus.collectAsState(initial = false)
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    var devMsg by remember { mutableStateOf<String?>(null) }
    // 2.5D 视差预研 demo（仅 Debug）：见《未来版本展望》§九
    var showParallaxDemo by remember { mutableStateOf(false) }
    var showAmbience by remember { mutableStateOf(false) }
    var showCardStyle by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }
    var showUnlockPreview by remember { mutableStateOf<String?>(null) }
    var showDesignSpike by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) {
                Text(stringResource(Res.string.account_back))
            }
            Spacer(Modifier.height(8.dp))

            // 页眉（D4）：此前这里连着三个居中标题 —— app 名、一句 tagline、「设置」，
            // 三个互相抢，而下面的开关行却是左对齐，同一屏两套对齐方式。
            // 现在只留一个左对齐页眉，tagline 降为小字。
            //
            // （更早还有一块 120dp 的 app 图标：本页原本是登录页，副标题至今仍用
            // login_subtitle，账号功能关闭后登录页的排版留了下来。）
            Text(
                text = stringResource(Res.string.account_title),
                style = MaterialTheme.typography.headlineMedium,
                color = GlimColors.Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(Res.string.login_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = GlimColors.InkSub,
            )
            Spacer(Modifier.height(18.dp))

            // v1.0 不展示账号区：Supabase 后端未就绪，登录必然失败。
            // 设置页其余功能（语言、提醒）不受影响 —— 本页同时是设置入口。
            if (FeatureFlags.ACCOUNTS_ENABLED) {
                if (loggedIn) {
                    LoggedInContent(authRepository)
                } else {
                    LoginForm(authRepository)
                }
            }

            // Pro 卡片：开关关着时整块不存在（v1.0 如此）。
            // v1.1 是买断：只有「已解锁 / 未解锁」两种状态，没有倒计时。
            // 购买入口由 T3 的 Paywall 提供，这里只呈现状态。
            if (FeatureFlags.PRO_ENABLED) {
                // 订阅商店状态：既为了显示真实价格，也让购买完成后这张卡立刻翻面
                // （ProService.state 一变就重组，owned 会被重新读一次）
                val store by ProService.state.collectAsState()
                val owned = Entitlements.isPro()
                // 进设置页刷一次：商品可能刚过审，也可能用户换了地区
                LaunchedEffect(Unit) { ProService.refresh() }
                SettingSection(title = "Glim+", index = 0) {
                    Text(
                        text = if (owned) {
                            stringResource(Res.string.pro_owned)
                        } else {
                            stringResource(Res.string.pro_locked)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(Res.string.ambience_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.InkSub,
                    )
                    if (!owned) {
                        // 价格由商店给。拿不到就什么都不显示 —— 不编一个数字，
                        // 也不写「稍后」：空白本身就是"商店没连上"的信号，下面那行会说为什么
                        store.priceText?.let { price ->
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${stringResource(Res.string.paywall_buy)} · $price",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlimColors.CreamOrangeDark,
                            )
                        }
                        // 商店诊断行。沙盒验收期间常驻（FeatureFlags.STORE_DIAGNOSIS_ROW），
                        // 之后只在**真的没连上**时出现 —— 那时它是在解释价格为什么是空的。
                        // 真机上没有日志可看，这行是唯一能分辨「后台没配对」和「代码有 bug」
                        // 的东西：《双端测试包发布步骤》§5 与《v1.1 沙盒验收清单》§1 对的就是它。
                        if (FeatureFlags.STORE_DIAGNOSIS_ROW || !store.ready || isDebugBuild) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${store.diagnosis.label()} · ${store.diagnosis.developerHint()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlimColors.InkSub,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    // 三个入口排成一列放在同一张卡里 —— 它们是同一件商品的三个面。
                    // 之前氛围与版式各带一段标题+说明浮在卡片外，看起来像三件不相干的事。
                    if (!owned) {
                        SettingEntry(stringResource(Res.string.paywall_entry_from_share)) {
                            showPaywall = true
                        }
                    }
                    SettingEntry(stringResource(Res.string.ambience_title)) { showAmbience = true }
                    SettingEntry(stringResource(Res.string.card_style_title)) { showCardStyle = true }
                }
            }

            // 给小猫改名（v1.0）：防止命名界面误退出无法再改；日常可随时改名
            var showRename by remember { mutableStateOf(false) }
            var renameInput by remember { mutableStateOf("") }
            val catName = cat?.name?.takeIf { it.isNotBlank() }
            SettingSection(title = stringResource(Res.string.rename_title), index = 1) {
            Text(
                text = catName?.let { stringResource(Res.string.rename_current, it) }
                    ?: stringResource(Res.string.rename_unnamed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            )
            TextButton(onClick = {
                renameInput = catName ?: ""
                showRename = true
            }) {
                Text(
                    text = stringResource(Res.string.rename_btn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            }
            if (showRename) {
                AlertDialog(
                    onDismissRequest = { showRename = false },
                    title = { Text(stringResource(Res.string.rename_title)) },
                    text = {
                        OutlinedTextField(
                            value = renameInput,
                            onValueChange = { renameInput = it },
                            label = { Text(stringResource(Res.string.rename_hint)) },
                            singleLine = true,
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            showRename = false
                            scope.launch {
                                val c = catRepository.getOrCreate()
                                val newName = renameInput.trim().ifBlank { null }
                                // 首次命名（此前未命名）→ 记录 namedAt；改名不覆盖原命名时刻
                                val namedAt = if (newName != null && c.namedAt == null) {
                                    com.chaozheng.glim.util.nowMillis()
                                } else {
                                    c.namedAt
                                }
                                catRepository.update(c.copy(name = newName, namedAt = namedAt))
                            }
                        }) {
                            Text(stringResource(Res.string.rename_save))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRename = false }) {
                            Text(stringResource(Res.string.rename_cancel))
                        }
                    },
                )
            }

            // 陪伴提醒 + 匿名分析：同属"它什么时候可以碰你"，收进同一张卡（D4）
            val reminderKey = "companion_reminder_enabled"
            var reminderOn by remember { mutableStateOf(prefsGetString(reminderKey) == "1") }
            val analyticsKey = "analytics_enabled"
            var analyticsOn by remember { mutableStateOf(prefsGetString(analyticsKey) != "0") }
            SettingSection(title = stringResource(Res.string.reminder_title), index = 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.reminder_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (reminderOn) {
                            stringResource(Res.string.reminder_on)
                        } else {
                            stringResource(Res.string.reminder_desc)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    )
                }
                Switch(
                    checked = reminderOn,
                    onCheckedChange = { on ->
                        reminderOn = on
                        prefsSetString(reminderKey, if (on) "1" else "0")
                        if (on) requestNotificationPermissionIfNeeded()
                        scheduleCompanionReminder(on, catName, com.chaozheng.glim.util.contentLanguage() == "en")
                    },
                )
            }

            // 帮助改进 Glim（匿名分析开关，PostHog）
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.analytics_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (analyticsOn) {
                            stringResource(Res.string.analytics_on)
                        } else {
                            stringResource(Res.string.analytics_desc)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    )
                }
                Switch(
                    checked = analyticsOn,
                    onCheckedChange = { on ->
                        analyticsOn = on
                        prefsSetString(analyticsKey, if (on) "1" else "0")
                        analyticsSetEnabled(on)
                    },
                )
            }

            }

            // 界面语言（首次打开跟随系统，这里可手动更换）
            SettingSection(title = stringResource(Res.string.settings_lang_title), index = 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LangPill(stringResource(Res.string.settings_lang_system), lang == "system") { onLangChange("system") }
                LangPill(stringResource(Res.string.settings_lang_zh), lang == "zh") { onLangChange("zh") }
                LangPill(stringResource(Res.string.settings_lang_en), lang == "en") { onLangChange("en") }
            }

            // 数据导出：v1.0 无账号无云同步，换机即数据全失。
            // 导出是用户保住记录的唯一途径，也是 GDPR/CCPA 数据可携带权的落点。
            // 走系统分享而非写文件：两端已有 shareText，无需新增权限与 FileProvider。
            // iOS 上语言覆盖需重启进程才生效（系统限制），此处明确告知，
            // 避免用户以为开关无效 —— 那正是它此前给人的印象。
            if (langNeedsRestart) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.settings_lang_restart),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            }

            SettingSection(title = stringResource(Res.string.export_title), index = 4) {
            Text(
                text = stringResource(Res.string.export_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            )
            Spacer(Modifier.height(10.dp))
            val csvLabel = stringResource(Res.string.export_csv)
            val jsonLabel = stringResource(Res.string.export_json)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = {
                    scope.launch {
                        shareText(DataExport.toCsv(focusRepository.allSessions()))
                    }
                }) { Text(csvLabel) }

                FilledTonalButton(onClick = {
                    scope.launch {
                        shareText(
                            DataExport.toJson(
                                sessions = focusRepository.allSessions(),
                                cat = catRepository.getOrCreate(),
                                exportedAtMillis = nowMillis(),
                                appVersion = "1.0",
                            )
                        )
                    }
                }) { Text(jsonLabel) }
            }
            }

            // DEV 功能（仅 Debug 构建显示；Release 移除）
            if (isDebugBuild) {
                val resetDoneMsg = stringResource(Res.string.dev_reset_done)
                Spacer(Modifier.height(28.dp))
                TextButton(onClick = {
                    scope.launch {
                        devRepository.resetAll()
                        devMsg = resetDoneMsg
                    }
                }) {
                    Text(
                        text = stringResource(Res.string.dev_reset),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                TextButton(onClick = { showPaywall = true }) {
                    Text(
                        text = "Glim+ 付费墙（出审核截图用）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
                TextButton(onClick = {
                    // 挑一款造型最鲜明的，方便一眼看出耳朵有没有被削
                    showUnlockPreview = com.chaozheng.glim.model.SkinIds.PHOENIX
                }) {
                    Text(
                        text = "皮肤解锁揭晓（调动效用）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
                TextButton(onClick = { showCardStyle = true }) {
                    Text(
                        text = "日记卡版式（Glim+ 内容）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
                TextButton(onClick = { showAmbience = true }) {
                    Text(
                        text = "氛围包（Glim+ 内容）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
                TextButton(onClick = { showDesignSpike = true }) {
                    Text(
                        text = "设计尖峰（纸纹 / 叠底 / 手账装饰）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
                TextButton(onClick = { showParallaxDemo = true }) {
                    Text(
                        text = "视差 Demo（2.5D 预研）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
                devMsg?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        if (showPaywall) {
            com.chaozheng.glim.ui.paywall.PaywallHost(
                form = cat?.formLevel ?: 1,
                awakened = cat?.awakened ?: false,
                skinId = cat?.currentSkinId ?: com.chaozheng.glim.model.SkinIds.MAINE_COON,
                surface = "settings",
                onClose = { showPaywall = false },
            )
        }

        showUnlockPreview?.let { previewSkin ->
            com.chaozheng.glim.ui.skins.SkinUnlockDialog(
                skinId = previewSkin,
                onDismiss = { showUnlockPreview = null },
            )
        }

        if (showCardStyle) {
            com.chaozheng.glim.ui.card.CardStyleScreen(
                form = cat?.formLevel ?: 1,
                awakened = cat?.awakened ?: false,
                skinId = cat?.currentSkinId ?: com.chaozheng.glim.model.SkinIds.MAINE_COON,
                onBack = { showCardStyle = false },
            )
        }

        if (showAmbience) {
            com.chaozheng.glim.ui.ambience.AmbienceScreen(
                onBack = { showAmbience = false },
                catRepository = catRepository,
            )
        }

        if (showDesignSpike) {
            com.chaozheng.glim.ui.dev.DesignSpikeScreen(onBack = { showDesignSpike = false })
        }

        if (showParallaxDemo) {
            com.chaozheng.glim.ui.dev.ParallaxDemoScreen(onBack = { showParallaxDemo = false })
        }
    }
}

@Composable
private fun LoginForm(authRepository: AuthRepository) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val socialLogin: (Boolean) -> Unit = { isGoogle ->
        scope.launch {
            loading = true
            error = null
            try {
                if (isGoogle) authRepository.signInWithGoogle() else authRepository.signInWithApple()
                // 成功：sessionStatus flow 自动切换为已登录
            } catch (e: Exception) {
                error = friendlyError(e)
            } finally {
                loading = false
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(Res.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(28.dp))

        // 一键登录（浏览器 OAuth 流程）
        OutlinedButton(
            onClick = { socialLogin(true) },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.login_google))
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { socialLogin(false) },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.login_apple))
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(Res.string.login_or),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(Res.string.login_email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(Res.string.login_password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
        )

        error?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    error = "请输入邮箱和密码"
                    return@Button
                }
                scope.launch {
                    loading = true
                    error = null
                    try {
                        if (isRegister) {
                            authRepository.signUpWithEmail(email.trim(), password)
                        } else {
                            authRepository.signInWithEmail(email.trim(), password)
                        }
                        // 成功：sessionStatus flow 自动切换为已登录
                    } catch (e: Exception) {
                        error = friendlyError(e)
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.height(20.dp).fillMaxWidth(0.1f),
                    strokeWidth = 2.dp,
                )
            } else {
                Text(stringResource(if (isRegister) Res.string.register_submit else Res.string.login_submit))
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { isRegister = !isRegister }) {
            Text(
                stringResource(
                    if (isRegister) Res.string.login_switch_signin else Res.string.login_switch_register
                )
            )
        }
    }
}

@Composable
private fun LoggedInContent(authRepository: AuthRepository) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { email = authRepository.currentUserEmail() }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("🐱", style = MaterialTheme.typography.displayMedium)
        Text(stringResource(Res.string.account_email_label), style = MaterialTheme.typography.titleSmall)
        email?.let {
            Text(it, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { scope.launch { authRepository.signOut() } },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.account_sign_out))
        }
        Text(
            text = stringResource(Res.string.account_sync_line),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
    }
}

/** 语言选项胶囊 */
/**
 * 设置页的一个分区：左对齐小标题 + 一张纸卡（D4）。
 *
 * 此前整页是「居中小标题 → 若干行文字 → 再一个居中小标题」，没有容器，
 * 看不出哪几行属于同一件事；而行内容又是左对齐的，同屏两套对齐方式。
 */
/** 设置卡里的一行入口：左文字、右箭头，整行可点 */
@Composable
private fun SettingEntry(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .squishyClick(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text("›", style = MaterialTheme.typography.bodyMedium, color = GlimColors.InkSub)
    }
}

@Composable
private fun SettingSection(
    title: String,
    modifier: Modifier = Modifier,
    /** 同一屏里的序号，用来错开进场（D5） */
    index: Int = 0,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth().paperDrop(index)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = GlimColors.InkSub,
        )
        Spacer(Modifier.height(8.dp))
        CozyCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                content = content,
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun LangPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val textColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    }
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = textColor,
    )
}

private fun friendlyError(e: Throwable): String {
    val m = e.message ?: "未知错误"
    return when {
        m.contains("already registered") -> "该邮箱已注册，请直接登录"
        m.contains("invalid credentials") -> "邮箱或密码不正确"
        m.contains("Failed to fetch") || m.contains("Unresolved address") || m.contains("Unable to resolve") ->
            "网络异常：请检查 SupabaseConfig 是否已填真实 URL/anon key，并确认网络可用"
        else -> m
    }
}
