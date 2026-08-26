package com.chaozheng.glim.model

/** 意图标签（v1.2：6 大意图；自定义标签在 v1.1） */
data class FocusIntent(
    val id: String,
    val nameKey: String,
    val colorHex: String,
)

object FocusIntents {
    val all: List<FocusIntent> = listOf(
        FocusIntent("study", "intent_study", "#7FB3D5"),
        FocusIntent("deep_work", "intent_deep_work", "#E67E22"),
        FocusIntent("reading", "intent_reading", "#82B366"),
        FocusIntent("coding", "intent_coding", "#6C5CE7"),
        FocusIntent("creative", "intent_creative", "#E84393"),
        FocusIntent("meditation", "intent_meditation", "#A3CB38"),
    )

    fun byId(id: String?): FocusIntent? = all.firstOrNull { it.id == id }
}
