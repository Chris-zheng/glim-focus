package com.chaozheng.glim.domain.widget

import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.util.startOfTodayMillis
import com.chaozheng.glim.util.todayEpochDay

/**
 * 从仓库重建并同步小组件快照。
 *
 * 专注结算和改记录那两条路径手里已经有算好的值（而且正处在事务中段），各自构造
 * 快照；这个函数是给**只改了一只猫的某一个字段**的地方用的 —— 眼下就是换装：
 * 皮肤变了，分钟数、天数、日记一个都没动，没理由让调用方把它们全重算一遍。
 *
 * 换装不同步的后果不是"慢一拍"，而是前后矛盾：应用里已经是凤凰，桌面上还是幼猫，
 * 而用户刚刚做的就是换装这一个动作。
 */
suspend fun refreshWidgetFromRepositories(
    focusRepository: FocusRepository,
    catRepository: CatRepository,
    diaryRepository: DiaryRepository,
    isPro: () -> Boolean = { Entitlements.isPro() },
) {
    val cat = catRepository.getOrCreate()
    syncWidget(
        widgetSnapshotFor(
            WidgetSnapshot(
                todayMinutes = (focusRepository.todaySeconds(startOfTodayMillis()) / 60).toInt(),
                formLevel = cat.formLevel,
                catName = cat.name.orEmpty(),
                awakened = cat.awakened,
                todaySentence = diaryRepository.latestSentence().orEmpty(),
                activeDays = focusRepository.activeDays(),
                lastUpdatedMillis = nowMillis(),
                snapshotEpochDay = todayEpochDay(),
                skinId = cat.currentSkinId,
            ),
            isPro = isPro(),
        )
    )
}
