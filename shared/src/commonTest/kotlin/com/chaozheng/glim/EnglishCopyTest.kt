package com.chaozheng.glim

import com.chaozheng.glim.domain.diary.DiaryTemplates
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * 英文文案里最容易复发的两类「中译英」错误。
 *
 * 两者都不会报错、不会崩，只会让英文读起来像机翻 ——
 * 而这正是最难在代码评审里被发现的一类问题。
 */
class EnglishCopyTest {

    /** 英文里 {intent} 会填成 studying / reading / coding / creating 等动名词，
     *  以及 deep work / meditation 等名词短语。"did studying"、"doing reading" 都不成立。 */
    @Test
    fun `英文模板不能把 intent 当动词宾语用`() {
        val bad = mutableListOf<String>()
        for (category in DiaryTemplates.categories("en")) {
            val pool = DiaryTemplates.mainPool(category, "en") + DiaryTemplates.codaPool(category, "en")
            for (t in pool) {
                for (pattern in listOf("did {intent}", "doing {intent}", "were {intent}", "do {intent}")) {
                    if (t.contains(pattern)) bad += "[$category] $t"
                }
            }
        }
        assertTrue(
            bad.isEmpty(),
            "{intent} 会填成动名词或名词短语，不能跟在 did/doing/were 后面：\n" + bad.joinToString("\n"),
        )
    }

    /** 中文没有复数变化，直译成英文就会写出 "1 sessions"、"1 more times"、"day(s)"。 */
    @Test
    fun `英文模板里不出现回避单复数的括号写法`() {
        val bad = mutableListOf<String>()
        for (category in DiaryTemplates.categories("en")) {
            val pool = DiaryTemplates.mainPool(category, "en") + DiaryTemplates.codaPool(category, "en")
            for (t in pool) {
                if (t.contains("(s)") || t.contains("(es)")) bad += "[$category] $t"
            }
        }
        assertTrue(bad.isEmpty(), "用 plurals 分写单复数，别用 (s) 回避：\n" + bad.joinToString("\n"))
    }
}
