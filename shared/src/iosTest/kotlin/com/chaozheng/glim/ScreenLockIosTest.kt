package com.chaozheng.glim

import com.chaozheng.glim.util.consumeLockedWhileAway
import kotlin.test.Test
import kotlin.test.assertFalse

/**
 * 回归：进入专注页即崩溃（EXC_BAD_ACCESS in objc_opt_respondsToSelector ← NSLog）。
 *
 * LifecycleEventEffect(ON_START) 在注册时就会补发 ON_START，于是一进专注页就调用
 * consumeLockedWhileAway()。它原来用 NSLog("...%@", kotlinString) 打日志 ——
 * Kotlin/Native 不会把可变参数里的 Kotlin String 桥接成 NSString，
 * "false" 的字节被当成对象指针解引用（崩溃地址 0x65736c617e 就是 "false" 的 ASCII）。
 *
 * 这个调用路径不碰 UIApplication（没有进行中的后台任务），可以直接在测试进程里跑。
 */
class ScreenLockIosTest {

    @Test
    fun consumeLockedWhileAway_doesNotCrash_andDefaultsToNotLocked() {
        assertFalse(consumeLockedWhileAway())
        // 连续调用（每次回到专注页都会触发）同样安全，且状态已被消费
        assertFalse(consumeLockedWhileAway())
    }
}
