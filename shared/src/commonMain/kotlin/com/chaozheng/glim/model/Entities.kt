package com.chaozheng.glim.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 专注会话（同步地基：UUID 幂等键 + updatedAt LWW + tombstone 软删除） */
@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    val startedAt: Long,
    val endedAt: Long,
    val plannedSeconds: Long,
    val actualSeconds: Long,
    val intentId: String?,
    val expEarned: Int,
    val updatedAt: Long,
    val tombstone: Boolean = false,
    // 取值见 domain/focus/SettleReasons：
    // completed=跑满计划时长（到点 / 熄屏到点回来）, interrupted=离开超时, ended_early=长按主动告别
    val settleReason: String = "completed",
)

/** 猫咪档案（单只默认猫；皮肤=外观层，形态=成长层） */
@Entity(tableName = "cat_profile")
/**
 * 猫咪档案。
 *
 * ⚠️ 同步注意：[exp]/[completedMinutes]/[formLevel] 是结算时增量累加的派生量，
 * **不能**和其他表一样走 updatedAt LWW 合并 —— 两台设备各自离线专注过时，
 * 单行谁后写谁赢，另一台的分钟数会丢。正确做法是同步完 focus_sessions 后
 * 从会话重算。详见《未来开发计划》§二·C。
 */
data class CatProfileEntity(
    @PrimaryKey val id: String = "default",
    val exp: Long = 0,
    val formLevel: Int = 1,
    val currentSkinId: String = SkinIds.MAINE_COON,
    val name: String? = null,           // 睁眼仪式中由用户命名
    val namedAt: Long? = null,          // 命名时刻（v1.0 起记录；纪念日 100/365 天依赖，补不回来）
    val awakened: Boolean = false,      // 首次专注完成 → 睁眼（此前显示闭眼小猫）
    val completedMinutes: Long = 0,     // 完成时长（完成=跑满计划时长），形态升级依据
    val lastIntentId: String? = null,   // 上次专注意图（下次自动预选；跨端同步）
    val updatedAt: Long = 0,
    val tombstone: Boolean = false,
)

/** 皮肤拥有记录（解锁即入库，随账号同步） */
@Entity(tableName = "skin_ownership")
data class SkinOwnershipEntity(
    @PrimaryKey val skinId: String,
    val unlockedAt: Long,
    val updatedAt: Long,
    val tombstone: Boolean = false,
)

/**
 * 猫咪日记（E-01：《沉浸感构想》B-1）：
 * 每天一条，猫的视角第一人称记录"关于你"的一天。纯本地，不同步。
 * id = date（yyyy-MM-dd），同一天覆盖（防重复）。
 */
@Entity(tableName = "cat_diary")
data class CatDiaryEntity(
    @PrimaryKey val id: String,
    val date: String,               // yyyy-MM-dd
    val sentence: String,           // 生成的日记句（含槽位填充后）
    val sessionId: String?,         // 来源会话 id（可选）
    val updatedAt: Long,
    /** 用户自己留的一句话（可选）；同一天多次专注时不会被覆盖 */
    val note: String? = null,
)

/**
 * 灯下信（E-04）：每周日生成的周报，猫写的一封信。纯本地。
 * id = weekStart（本周一日期），每周覆盖。
 */
@Entity(tableName = "cat_letter")
data class CatLetterEntity(
    @PrimaryKey val id: String,
    val weekStart: String,          // yyyy-MM-dd（本周一）
    val content: String,            // 完整信内容（含落款）
    val updatedAt: Long,
)
