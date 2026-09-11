package com.chaozheng.glim

import com.chaozheng.glim.ui.share.SHARE_CARD_H
import com.chaozheng.glim.ui.share.SHARE_CARD_W
import com.chaozheng.glim.ui.share.isShareable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 分享卡的尺寸与可分享判断。
 *
 * 尺寸值得钉住：4:5 是小红书与 Instagram 竖屏信息流占版面最大的比例，
 * 被人随手改成 1:1 或 16:9 都会让这张图在信息流里变小，
 * 而这是这个 app 唯一的零成本获客回路。
 */
class ShareCardTest {

    @Test
    fun `分享卡保持 4 比 5`() {
        assertEquals(1080, SHARE_CARD_W)
        assertEquals(1350, SHARE_CARD_H)
        assertEquals(4f / 5f, SHARE_CARD_W.toFloat() / SHARE_CARD_H, 0.001f)
    }

    @Test
    fun `空内容不生成卡片`() {
        assertFalse(isShareable(null))
        assertFalse(isShareable(""))
        assertFalse(isShareable("   "))
        assertTrue(isShareable("它记得你来过"))
    }
}
