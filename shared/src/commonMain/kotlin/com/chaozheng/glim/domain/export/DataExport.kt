package com.chaozheng.glim.domain.export

import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity

/**
 * 本地数据导出。
 *
 * v1.0 没有账号也没有云同步，这意味着**换手机等于数据全失**。
 * 导出是用户保住自己专注记录的唯一途径，也是 GDPR/CCPA 数据可携带权的落点。
 *
 * 实现上刻意走系统分享（shareText）而非写文件 + FileProvider：
 * 两端已有 shareText 的 expect/actual，无需新增平台代码与权限声明；
 * 用户可直接存到「文件」「备忘录」或发给自己。
 *
 * 局限：分享的是文本，会话量极大时（数千条）文本会很长。
 * 对 v1.0 的使用规模可接受；若将来需要真正的文件导出，
 * 再引入平台侧的写文件与 FileProvider。
 */
object DataExport {

    /** CSV：给电子表格/数据分析用，字段顺序稳定，不随版本调整 */
    fun toCsv(sessions: List<FocusSessionEntity>): String {
        val header = "id,startedAt,endedAt,plannedSeconds,actualSeconds,intentId,settleReason,expEarned"
        if (sessions.isEmpty()) return header
        return buildString {
            append(header)
            sessions.sortedBy { it.startedAt }.forEach { s ->
                append('\n')
                append(csv(s.id)); append(',')
                append(s.startedAt); append(',')
                append(s.endedAt); append(',')
                append(s.plannedSeconds); append(',')
                append(s.actualSeconds); append(',')
                append(csv(s.intentId ?: "")); append(',')
                append(csv(s.settleReason)); append(',')
                append(s.expEarned)
            }
        }
    }

    /** JSON：给程序化恢复用，含猫咪档案与汇总 */
    fun toJson(
        sessions: List<FocusSessionEntity>,
        cat: CatProfileEntity?,
        exportedAtMillis: Long,
        appVersion: String,
    ): String {
        val totalSeconds = sessions.sumOf { it.actualSeconds }
        return buildString {
            append("{\n")
            append("""  "app": "Glim Focus",""").append('\n')
            append("""  "version": "${esc(appVersion)}",""").append('\n')
            append("""  "exportedAt": $exportedAtMillis,""").append('\n')
            append("""  "sessionCount": ${sessions.size},""").append('\n')
            append("""  "totalSeconds": $totalSeconds,""").append('\n')
            append("""  "cat": """)
            if (cat == null) append("null") else {
                append("{")
                append(""""name": "${esc(cat.name ?: "")}", """)
                append(""""exp": ${cat.exp}, """)
                append(""""formLevel": ${cat.formLevel}, """)
                append(""""completedMinutes": ${cat.completedMinutes}, """)
                append(""""awakened": ${cat.awakened}""")
                append("}")
            }
            append(",\n")
            append("""  "sessions": [""")
            sessions.sortedBy { it.startedAt }.forEachIndexed { i, s ->
                if (i > 0) append(',')
                append("\n    {")
                append(""""id": "${esc(s.id)}", """)
                append(""""startedAt": ${s.startedAt}, """)
                append(""""endedAt": ${s.endedAt}, """)
                append(""""plannedSeconds": ${s.plannedSeconds}, """)
                append(""""actualSeconds": ${s.actualSeconds}, """)
                append(""""intentId": ${s.intentId?.let { "\"${esc(it)}\"" } ?: "null"}, """)
                append(""""settleReason": "${esc(s.settleReason)}", """)
                append(""""expEarned": ${s.expEarned}""")
                append("}")
            }
            if (sessions.isNotEmpty()) append("\n  ")
            append("]\n}")
        }
    }

    /** CSV 转义：含分隔符/引号/换行时加引号并双写内部引号 */
    private fun csv(v: String): String =
        if (v.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + v.replace("\"", "\"\"") + "\""
        } else v

    /** JSON 字符串转义（仅覆盖本数据可能出现的字符：猫咪名字为用户输入） */
    private fun esc(v: String): String = buildString {
        v.forEach { c ->
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (c < ' ') append("\\u").append(c.code.toString(16).padStart(4, '0')) else append(c)
            }
        }
    }
}
