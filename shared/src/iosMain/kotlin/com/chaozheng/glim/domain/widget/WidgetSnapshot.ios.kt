package com.chaozheng.glim.domain.widget

import platform.Foundation.NSUserDefaults

actual fun syncWidgetSnapshot(snapshot: WidgetSnapshot) {
    try {
        val groupDefaults = NSUserDefaults(suiteName = "group.com.chaozheng.glim") ?: NSUserDefaults.standardUserDefaults
        groupDefaults.setInteger(snapshot.todayMinutes.toLong(), forKey = "todayMinutes")
        groupDefaults.setInteger(snapshot.formLevel.toLong(), forKey = "formLevel")
        groupDefaults.setObject(snapshot.catName, forKey = "catName")
        groupDefaults.setBool(snapshot.awakened, forKey = "awakened")
        groupDefaults.setObject(snapshot.todaySentence, forKey = "todaySentence")
        groupDefaults.setInteger(snapshot.activeDays.toLong(), forKey = "activeDays")
        groupDefaults.setDouble(snapshot.lastUpdatedMillis.toDouble(), forKey = "lastUpdatedMillis")
        groupDefaults.setInteger(snapshot.snapshotEpochDay, forKey = "snapshotEpochDay")
        groupDefaults.setBool(snapshot.unlocked, forKey = "unlocked")
        groupDefaults.synchronize()
    } catch (_: Throwable) {
        // 静默容错
    }
}
