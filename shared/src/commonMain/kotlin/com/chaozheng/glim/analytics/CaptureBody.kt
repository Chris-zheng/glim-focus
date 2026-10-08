package com.chaozheng.glim.analytics

/**
 * PostHog capture 请求体的构造。
 *
 * 为什么手写 JSON 而不是引序列化库：要发的就是四个字段，
 * 而 `iosMain` 现在零 JSON 依赖 —— 为这点内容引一个库不划算。
 * 代价是**转义要自己做**，这正是把它抽到 commonMain 并配单测的理由：
 * 转义写错不会有编译错误，只会让事件静默丢失或把后端的解析打挂。
 *
 * 隐私口径与 Android 侧一致：只带事件名与少量数值/布尔属性，
 * 不带任何用户内容（专注主题、日记句子、邮箱）。
 */

/** 转义 JSON 字符串字面量的内容部分（不含两侧引号）。*/
internal fun jsonEscape(raw: String): String {
    val sb = StringBuilder(raw.length + 8)
    for (ch in raw) {
        when (ch) {
            '"' -> sb.append("\\\"")
            '\\' -> sb.append("\\\\")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            '\b' -> sb.append("\\b")
            '\u000C' -> sb.append("\\f")
            else ->
                // 控制字符必须转成 \uXXXX；其余（含中文）按 UTF-8 原样发出
                if (ch < ' ') {
                    sb.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                } else {
                    sb.append(ch)
                }
        }
    }
    return sb.toString()
}

/** 把属性值渲染成 JSON 字面量。未知类型按字符串处理（宁可多一对引号，也不要发出非法 JSON）。*/
internal fun jsonValue(value: Any?): String = when (value) {
    null -> "null"
    is Boolean -> value.toString()
    is Int, is Long, is Short, is Byte -> value.toString()
    is Float, is Double -> {
        val d = (value as Number).toDouble()
        // NaN / Infinity 不是合法 JSON
        if (d.isNaN() || d.isInfinite()) "null" else value.toString()
    }
    is String -> "\"${jsonEscape(value)}\""
    else -> "\"${jsonEscape(value.toString())}\""
}

/**
 * 构造 capture 请求体。
 *
 * @param properties null 值会被原样发出（PostHog 接受），与 Android 侧「过滤 null」的差异
 *   仅影响后端看到的字段是否存在，不影响事件计数。
 */
fun buildCaptureBody(
    apiKey: String,
    event: String,
    distinctId: String,
    properties: Map<String, Any?>,
    timestampIso: String,
): String {
    val props = properties.entries.joinToString(",") { (k, v) -> "\"${jsonEscape(k)}\":${jsonValue(v)}" }
    return """{"api_key":"${jsonEscape(apiKey)}","event":"${jsonEscape(event)}",""" +
        """"distinct_id":"${jsonEscape(distinctId)}","timestamp":"${jsonEscape(timestampIso)}",""" +
        """"properties":{$props}}"""
}
